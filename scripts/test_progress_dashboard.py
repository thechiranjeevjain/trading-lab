from datetime import timedelta
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from progress_dashboard import Conflict, EMPTY, ROOT, Tracker, read_study_links, row, today_ist


class DashboardTrackerTest(unittest.TestCase):
    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        path = Path(tmp.name) / "PROGRESS.md"
        (path.parent / "SENIOR_ROUNDS.json").write_bytes((ROOT / "curriculum/SENIOR_ROUNDS.json").read_bytes())
        lines = [
            "# Progress", "", "### Session log", "",
            "| Date | Time | Minutes | Block | Work | Evidence | Next |", "|---|---|---|---|---|---|---|",
            "", "## Daily status", "",
            "| Day | Planned | Last | Passed | Status | Score | Evidence | Next |",
            "|---|---|---|---|---|---|---|---|",
        ]
        begin = today_ist() - timedelta(days=10)
        for day in range(1, 46):
            lesson = path.parent / f"day-{day:02d}" / "README.md"
            lesson.parent.mkdir()
            hours = "\n".join(f"| H{hour} | {hour+6:02d}:00–{hour+7:02d}:00 | Coding |" for hour in range(1, 5))
            lesson.write_text(f"# Day {day:02d} — Monday — Intro\n{hours}\n", encoding="utf-8")
            lines.append(row([f"[{day:02d}](day-{day:02d}/README.md)", (begin + timedelta(days=day-1)).isoformat(),
                              EMPTY, EMPTY, "Pending", EMPTY, EMPTY, EMPTY]))
        path.write_text("\n".join(lines) + "\n", encoding="utf-8")
        self.tracker = Tracker(path)

    def entry(self, **overrides):
        return {"revision": self.tracker.snapshot()["revision"], "day": 1, "date": today_ist().isoformat(),
                "block": "H1", "minutes": 35, "activity": "Read A | B and ran .\\mvnw.cmd", **overrides}

    def test_session_keeps_markdown_and_does_not_mark_a_pass(self):
        response = self.tracker.save("session", self.entry(start="07:10", end="07:45", evidence="Baseline smoke"))
        self.assertEqual(response["days"][0]["status"], "In progress")
        self.assertEqual(response["days"][0]["score"], EMPTY)
        self.assertEqual(response["sessions"][0]["activity"], "Read A | B and ran .\\mvnw.cmd")
        self.assertEqual(response["sessions"][0]["time"], "07:10–07:45")
        self.assertEqual(response["sessions"][0]["evidence"], "Reported · Baseline smoke")
        self.assertEqual(Tracker(self.tracker.path).snapshot(), response)

    def test_requires_session_and_keeps_retry_history_after_passing(self):
        def mark(checks):
            return self.entry(marks=[2] * 6, critical=checks, evidence="Acceptance suite output", next="Recheck overflow")
        with self.assertRaisesRegex(ValueError, "Log a study session"):
            self.tracker.save("assessment", mark(True))
        self.tracker.save("session", self.entry())
        retry = self.tracker.save("assessment", mark(False))
        self.assertEqual(retry["days"][0]["status"], "Retry needed")
        passed = self.tracker.save("assessment", mark(True))
        self.assertEqual(passed["days"][0]["status"], "Passed")
        self.assertEqual(passed["days"][0]["passed"], today_ist().isoformat())
        followup = self.tracker.save("session", self.entry(block="Catch-up"))
        self.assertEqual(followup["days"][0]["status"], "Passed")
        self.assertEqual(len(followup["sessions"]), 4)
        self.assertIn("critical checks open", followup["sessions"][1]["activity"])

    def test_stale_write_and_future_date_leave_tracker_unchanged(self):
        stale = self.entry()
        with self.assertRaises(ValueError):
            self.tracker.save("session", self.entry(date=(today_ist() + timedelta(days=1)).isoformat()))
        self.tracker.save("session", self.entry())
        with self.assertRaises(Conflict):
            self.tracker.save("session", stale)
        self.assertEqual(len(self.tracker.snapshot()["sessions"]), 1)

    def test_tracks_round_evidence_independently_and_keeps_retries(self):
        def mark(checks, round_id="recruiter", **overrides):
            return self.entry(round=round_id, marks=[2] * 6, critical=checks, minutes=None,
                              evidence="Observed synthetic mock", next="Rehearse scope", **overrides)
        retry = self.tracker.save("round", mark(False))
        self.assertEqual(retry["rounds"][0]["status"], "Retry needed")
        self.assertEqual(retry["days"][3]["status"], "In progress")
        self.assertEqual(retry["days"][3]["score"], EMPTY)
        passed = self.tracker.save("round", mark(True))
        self.assertEqual(passed["rounds"][0]["status"], "Passed")
        self.assertEqual(passed["rounds"][0]["attempts"], 2)
        self.assertEqual([item["status"] for item in passed["roundAttempts"]], ["Retry needed", "Passed"])
        self.assertEqual(passed["roundAttempts"][0]["minutes"], EMPTY)
        self.assertEqual(passed["sessions"], [])

    def test_rejects_unknown_round_and_requires_the_scheduled_variant(self):
        data = self.entry(round="unlisted", marks=[2] * 6, critical=True, evidence="Fixture")
        with self.assertRaisesRegex(ValueError, "scheduled senior round"):
            self.tracker.save("round", data)
        data["round"] = "tech-lead"
        with self.assertRaisesRegex(ValueError, "variant"):
            self.tracker.save("round", data)
        data["variant"] = "People manager"
        result = self.tracker.save("round", data)
        self.assertEqual(result["roundAttempts"][0]["variant"], "People manager")

    def test_study_links_keep_blank_exercises_and_junit_apart_from_references(self):
        doc = (ROOT / "curriculum/day-16/README.md").read_text(encoding="utf-8")
        links = read_study_links(doc, 16)
        self.assertEqual([[item["label"] for item in group] for group in links["practice"]],
                         [["48 · Manual LRU", "JUnit 48"], ["64 · Concurrent LRU", "JUnit 64"]])
        self.assertEqual([group[0]["href"] for group in links["review"]],
                         ["/study-source/16/5#L114", "/study-source/16/6"])
        misplaced = doc.replace("../../../TechStudyNotes/Concurrency/", "../../../TechStudyNotes/Codes/DSA10days/", 1)
        with self.assertRaisesRegex(ValueError, "Invalid study link"):
            read_study_links(misplaced, 16)


if __name__ == "__main__":
    unittest.main()
