from datetime import timedelta
from pathlib import Path
from shutil import copyfile
from tempfile import TemporaryDirectory
import unittest

from progress_dashboard import Conflict, EMPTY, ROOT, TRACK_SECTIONS, Tracker, read_study_links, row, today_ist


class DashboardTrackerTest(unittest.TestCase):
    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        root = Path(tmp.name)
        path = root / "curriculum/PROGRESS.md"
        sources = ["curriculum/SENIOR_ROUNDS.json", "curriculum/COMPETENCIES.json", "curriculum/SYLLABUS.md",
                   "curriculum/ASSESSMENTS.md"]
        sources.extend({source for tracks in TRACK_SECTIONS.values() for _, source, _ in tracks})
        for source in sources:
            destination = root / source
            destination.parent.mkdir(parents=True, exist_ok=True)
            copyfile(ROOT / source, destination)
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
            copyfile(ROOT / "curriculum" / lesson.relative_to(path.parent), lesson)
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

    def test_resumes_short_sessions_and_moves_only_after_explicit_finish(self):
        partial = self.tracker.save(
            "session", self.entry(minutes=5, blockState="In progress", next="Run the overflow test")
        )
        first = partial["days"][0]
        self.assertEqual(first["resume"]["block"], "H1")
        self.assertEqual(first["resume"]["next"], "Run the overflow test")
        self.assertEqual(first["hours"][1]["state"], "Not started")
        reloaded = Tracker(self.tracker.path).snapshot()
        self.assertEqual(reloaded["days"][0]["resume"], first["resume"])

        continued = self.tracker.save("session", self.entry(minutes=3, blockState="In progress"))
        self.assertEqual(continued["days"][0]["resume"]["next"], "Run the overflow test")
        finished = self.tracker.save("session", self.entry(minutes=12, blockState="Finished"))
        self.assertEqual(finished["days"][0]["hours"][0]["state"], "Finished")
        self.assertEqual(finished["days"][0]["resume"]["block"], "H2")

        followup = self.tracker.save("session", self.entry(minutes=2))
        self.assertEqual(followup["days"][0]["hours"][0]["state"], "Finished")
        self.assertEqual(followup["days"][0]["resume"]["block"], "H2")
        self.assertEqual(sum(int(session["minutes"]) for session in followup["sessions"]), 22)

    def test_resumes_recent_open_block_of_an_already_unlocked_lesson(self):
        self.tracker.save("session", self.entry(blockState="Finished"))
        self.tracker.save("assessment", self.entry(marks=[2] * 6, critical=True, evidence="Baseline checks"))
        saved = self.tracker.save("session", self.entry(day=6, block="H2", blockState="In progress"))
        self.assertEqual(saved["nextDay"], 6)
        self.assertEqual(saved["days"][5]["resume"]["block"], "H2")
        finished = self.tracker.save("session", self.entry(day=6, block="H2", blockState="Finished"))
        self.assertEqual(finished["nextDay"], 2)
        self.assertEqual(finished["days"][5]["resume"]["block"], "H1")

    def test_preserves_legacy_sessions_on_read_and_migration(self):
        path = self.tracker.path
        original_row = [today_ist().isoformat(), "07:10–07:15", 5, "Day 01 · H1",
                        "Read A | B and ran .\\mvnw.cmd", "Reported", "Keep practising"]
        lines = path.read_text(encoding="utf-8").splitlines()
        separator = lines.index("|---|---|---|---|---|---|---|")
        lines.insert(separator + 1, row(original_row))
        path.write_text("\n".join(lines) + "\n", encoding="utf-8")
        before = path.read_bytes()
        legacy = self.tracker.snapshot()
        self.assertEqual(path.read_bytes(), before)
        self.assertEqual(legacy["sessions"][0]["blockState"], EMPTY)
        self.assertEqual(legacy["days"][0]["resume"]["block"], "H1")
        self.assertEqual(legacy["days"][0]["resume"]["state"], "In progress")
        migrated = self.tracker.save("session", self.entry(blockState="Finished"))
        self.assertEqual(migrated["sessions"][0], legacy["sessions"][0])
        self.assertIn("| Block state | Practice outcome | Changed constraint |", path.read_text(encoding="utf-8"))
        self.assertEqual(Tracker(path).snapshot(), migrated)

    def test_records_independence_and_changed_constraint_without_marking_lesson_passed(self):
        self.tracker.save("session", self.entry(practice="Guided attempt", evidence="Needed one hint"))
        before = self.tracker.path.read_bytes()
        with self.assertRaisesRegex(ValueError, "changed constraint"):
            self.tracker.save("session", self.entry(practice="Independent transfer", evidence="Ran the test"))
        with self.assertRaisesRegex(ValueError, "evidence"):
            self.tracker.save("session", self.entry(practice="Independent pass"))
        with self.assertRaisesRegex(ValueError, "scheduled block"):
            self.tracker.save("session", self.entry(block="Catch-up", blockState="Finished"))
        self.assertEqual(self.tracker.path.read_bytes(), before)
        self.tracker.save("session", self.entry(practice="Independent pass", evidence="Unaided green test"))
        changed = self.tracker.save("session", self.entry(
            block="Catch-up", practice="Independent transfer", constraint="Positive inputs | product overflows",
            evidence="Own boundary input rejected before the order was accepted",
        ))
        self.assertEqual([session["practice"] for session in changed["sessions"]],
                         ["Guided attempt", "Independent pass", "Independent transfer"])
        self.assertEqual(changed["sessions"][-1]["constraint"], "Positive inputs | product overflows")
        self.assertEqual(changed["days"][0]["status"], "In progress")
        self.assertEqual(changed["days"][1]["readiness"]["state"], "Blocked")

    def test_shows_test_design_only_at_scheduled_checkpoints(self):
        days = self.tracker.snapshot()["days"]
        self.assertEqual([day["day"] for day in days if "testDesign" in day["checks"]], [5, 11, 19, 25, 33, 39, 41])
        self.assertIn("before commit", days[40]["checks"]["testDesign"]["prompt"])
        self.assertTrue(days[40]["checks"]["testDesign"]["slot"].startswith("H2"))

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

    def test_readiness_unlocks_only_after_a_recorded_pass(self):
        initial = self.tracker.snapshot()["days"]
        self.assertEqual([day["day"] for day in initial if day["readiness"]["state"] == "Ready"], [1])
        self.assertEqual(initial[1]["readiness"]["blockers"], [1])
        self.assertEqual(initial[40]["readiness"]["blockers"], [5, 18, 26, 28, 30])

        self.tracker.save("session", self.entry(day=2))
        evidence = {"marks": [2] * 6, "critical": True, "evidence": "Synthetic lab output", "next": "Review"}
        before = self.tracker.path.read_bytes()
        with self.assertRaisesRegex(ValueError, "before passing Day 02: Day 01"):
            self.tracker.save("assessment", self.entry(day=2, **evidence))
        self.assertEqual(self.tracker.path.read_bytes(), before)

        started = self.tracker.save("session", self.entry())["days"]
        self.assertEqual(started[1]["readiness"]["state"], "Blocked")
        retry = self.tracker.save("assessment", self.entry(**{**evidence, "critical": False}))["days"]
        self.assertEqual(retry[0]["status"], "Retry needed")
        self.assertEqual(retry[1]["readiness"]["state"], "Blocked")
        unlocked = self.tracker.save("assessment", self.entry(**evidence))["days"]
        self.assertEqual(unlocked[0]["readiness"]["state"], "Passed")
        self.assertEqual([day["day"] for day in unlocked if day["readiness"]["state"] == "Ready"], [2, 6, 11, 31])
        self.assertEqual(unlocked[1]["readiness"]["blockers"], [])
        self.assertEqual(unlocked[2]["readiness"]["blockers"], [2])
        passed = self.tracker.save("assessment", self.entry(day=2, **evidence))["days"]
        self.assertEqual(passed[2]["readiness"]["state"], "Ready")

    def test_shows_real_learner_commands_quiz_and_combined_capstone(self):
        days = self.tracker.snapshot()["days"]
        self.assertIn("-Dtest=Day01ExerciseTest test", days[0]["checks"]["tests"][0]["commands"][0])
        self.assertTrue(days[0]["checks"]["quiz"][0].startswith("Why use ticks?"))
        self.assertTrue(all(len(day["checks"]["quiz"]) == 3 for day in days))
        combined = days[40]["checks"]["tests"][-1]
        self.assertEqual(combined["guide"], "/track-guide/41/3")
        self.assertTrue(any("-Dit.test=AeronEtcdKafkaReplayIT" in cmd for cmd in combined["commands"]))
        self.assertTrue(all("reference/" not in cmd for day in days for track in day["checks"]["tests"]
                            for cmd in track["commands"]))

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


    def test_competency_requires_all_three_claims_and_retains_attempts(self):
        self.assertEqual(len(self.tracker.snapshot()["harness"]["skills"]), 48)
        with self.assertRaisesRegex(ValueError, "one actual evidence"):
            self.tracker.save("competency", self.entry(skill="jmm"))
        first = self.tracker.save("competency", self.entry(skill="jmm", implement="Implemented owner | reader"))
        self.assertFalse(first["harness"]["skills"][0]["demonstrated"])
        second = self.tracker.save("competency", self.entry(
            skill="jmm", implement="Owner and reader", debug="Forced missing publication", explain="Release then acquire"))
        self.assertTrue(second["harness"]["skills"][0]["demonstrated"])
        self.assertEqual(len(second["harness"]["attempts"]), 2)
        self.assertEqual(second["harness"]["attempts"][0]["implement"], "Reported · Implemented owner | reader")
        self.assertEqual(second["days"][0]["status"], "Pending")
        self.assertEqual(second["sessions"], [])
        self.assertEqual(Tracker(self.tracker.path).snapshot(), second)

    def trial(self, mode, **overrides):
        trial = dict(pair="sample", rubric="identical fixture rubric", mode=mode, minutes=40,
                     units=1, total=3, passed=3, missed=0, interventions=1, rework=5,
                     tokens=None, cost="", explain=2, evidence="Synthetic acceptance output")
        return self.entry(**(trial | overrides))

    def test_pairs_trials_and_validates_quality_gate(self):
        baseline = self.tracker.save("trial", self.trial("Baseline"))
        self.assertIsNone(baseline["harness"]["pairs"][0]["leverage"])
        with self.assertRaisesRegex(ValueError, "same acceptance"):
            self.tracker.save("trial", self.trial("AI-assisted", total=4))
        with self.assertRaisesRegex(ValueError, "already has a trial"):
            self.tracker.save("trial", self.trial("Baseline"))
        matched = self.tracker.save("trial", self.trial("AI-assisted", minutes=20, tokens=1200, cost="0.0008"))
        self.assertEqual(matched["harness"]["pairs"][0]["leverage"], 2)
        self.assertEqual(matched["harness"]["pairs"][0]["assisted"]["cost"], "0.0008")
        self.assertEqual(matched["sessions"], [])
        self.assertEqual(matched["days"][0]["status"], "Pending")

    def test_trial_cannot_compare_failed_acceptance_or_zero_baseline(self):
        self.tracker.save("trial", self.trial("Baseline", units=0))
        no_baseline = self.tracker.save("trial", self.trial("AI-assisted"))
        self.assertIsNone(no_baseline["harness"]["pairs"][0]["leverage"])
        self.tracker.save("trial", self.trial("Baseline", pair="failed"))
        failed = self.tracker.save("trial", self.trial("AI-assisted", pair="failed", passed=2))
        self.assertIsNone(failed["harness"]["pairs"][1]["leverage"])
        with self.assertRaisesRegex(ValueError, "rework"):
            self.tracker.save("trial", self.trial("Baseline", pair="other", rework=41))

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
