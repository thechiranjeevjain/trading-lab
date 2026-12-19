"""Check timetable, lesson wiring and expected-red Surefire results."""
import argparse
from datetime import date, timedelta
import json
import os
from pathlib import Path
import re
from urllib.parse import unquote
from xml.etree import ElementTree

from progress_dashboard import STUDY_SOURCE, read_lesson_checks, read_study_links, read_syllabus, study_source

ROOT = Path(__file__).resolve().parents[1]
LEARNER_TESTS = ROOT / "curriculum/src/test/java"
REFERENCE_TESTS = ROOT / "reference/src/test/java"
GENERATED = {"target", ".git", ".lab-state", ".venv", ".terraform", "private"}

def lesson(day):
    return ROOT / "curriculum" / f"day-{day:02d}" / "README.md"

def check_timetable():
    first = date(2026, 12, 16)
    lessons = list((ROOT / "curriculum").glob("day-*/README.md"))
    assert len(lessons) == 45
    semester = (ROOT / "curriculum/SEMESTER.md").read_text(encoding="utf-8")
    calendar = (ROOT / "curriculum/calendar.ics").read_text(encoding="utf-8").replace("\n ", "")
    events = re.findall(r"BEGIN:VEVENT\n(.*?)\nEND:VEVENT", calendar, re.S)
    assert len(events) == 114
    assert sum(line.startswith("TZID:Asia/Kolkata") for line in calendar.splitlines()) == 1
    semester_blocks = re.split(r"(?m)^## \[Day \d{2} — .*?\n", semester)[1:]
    assert len(semester_blocks) == len(lessons)
    hour_rows = r"^\| H[1-4] \|[^\n]+$"
    total = 0
    tests = set()
    hour_bounds = {}
    syllabus_slots = {}
    linked_lessons = 0
    for n in range(1, 46):
        path = lesson(n)
        body = path.read_text(encoding="utf-8")
        resources = read_study_links(body, n)
        read_lesson_checks(ROOT, body, n)
        linked_lessons += bool(resources["practice"] or resources["review"])
        assert body.count("- [ ] ") == 6, path
        assert all(section in body for section in ("## Ten-minute reading", "## DSA and viva", "## Assignment and acceptance")), path
        assert len(re.findall(r"^\d\. .*Follow-up:", body, re.M)) == 3, path
        assert "Suggested commit message" in body, path
        session = first + timedelta(days=n-1)
        assert f"{session.day:02d} {session:%b %Y}" in body.splitlines()[0], path
        weekday = session.weekday()
        expected = (["06:30–07:30", "20:45–21:45"] if weekday < 2 else
                    ["07:00–08:00", "08:00–09:00"] if weekday < 5 else
                    ["07:30–08:30", "08:30–09:30", "09:30–10:30", "10:30–11:30"])
        hours = re.findall(r"^\| H[1-4] \| ([^| ]+) \|", body, re.M)
        assert hours == expected, (path, hours, expected)
        starts, ends = zip(*(hour.split("–") for hour in hours))
        study_window = f"{starts[0]}–{ends[-1]}" if starts[1:] == ends[:-1] else " and ".join(hours)
        syllabus_slots[n] = session.strftime("%a %d %b %Y"), study_window, len(hours)
        assert re.findall(hour_rows, body, re.M) == re.findall(hour_rows, semester_blocks[n - 1], re.M), path
        for line in re.findall(hour_rows, body, re.M):
            block, _, _, timeboxes, _ = (cell.strip() for cell in line[1:-1].split("|"))
            intervals = [(int(a), int(b)) for a, b in re.findall(r"(?:^| · )(\d\d)–(\d\d) ", timeboxes)]
            assert intervals and intervals[0][0] == 0 and intervals[-1][1] == 60, (path, timeboxes)
            assert all(a < b for a, b in intervals), (path, intervals)
            assert all(left[1] == right[0] for left, right in zip(intervals, intervals[1:])), (path, intervals)
            hour_bounds[n, block] = {bound for interval in intervals for bound in interval}
        for index, when in enumerate(hours, 1):
            event = events[total + index - 1]
            start, end = (clock.replace(":", "") for clock in when.split("–"))
            stamp = session.strftime("%Y%m%d")
            assert f"UID:day-{n:02d}-h{index}@tradinglab.local" in event
            assert f"DTSTART;TZID=Asia/Kolkata:{stamp}T{start}00" in event
            assert f"DTEND;TZID=Asia/Kolkata:{stamp}T{end}00" in event
        total += len(hours)
        learner_test = next(LEARNER_TESTS.rglob(f"Day{n:02d}ExerciseTest.java"))
        ref_test = REFERENCE_TESTS / learner_test.relative_to(LEARNER_TESTS)
        assert learner_test.read_bytes() == ref_test.read_bytes(), learner_test
        assert f"-Dtest={learner_test.stem} test" in body, path
        tests.add(learner_test)
        source = re.search(r"\]\(\.\./\.\./([^\s)]+/src/main/java/([^\s)]+))\)", body)
        assert source, path
        assert (ROOT / source.group(1)).is_file(), path
        assert (ROOT / "reference/src/main/java" / source.group(2)).is_file(), path
    assert len(tests) == 45 and total == 114
    assert len(re.findall(r"^\| H[1-4] \|", semester, re.M)) == total
    check_syllabus(syllabus_slots)
    check_senior_rounds(hour_bounds)
    questions = (ROOT / "curriculum/DSA.md").read_text(encoding="utf-8")
    assert re.findall(r"(?m)^## Day (\d{2}) — ", questions) == [f"{day:02d}" for day in range(1, 46)]
    check_ai_plan(hour_bounds)
    print("45 daily entries in the DSA question bank")
    print(f"{linked_lessons} lessons with linked Java practice or review")
    print(f"{len(lessons)} lessons, {total} hourly blocks and calendar events, {len(tests)} matching suites")


def check_syllabus(slots):
    syllabus = read_syllabus(ROOT / "curriculum/SYLLABUS.md")
    for number, lesson_info in syllabus.items():
        planned = lesson_info["date"], lesson_info["window"], lesson_info["hours"]
        assert planned == slots[number], f"Day {number:02d} syllabus schedule"
    edge_count = sum(len(day["prerequisites"]) for day in syllabus.values())
    print(f"{len(syllabus)} syllabus sessions match the timetable and respect {edge_count} prerequisite links")


def check_ai_plan(hour_bounds):
    catalog = json.loads((ROOT / "curriculum/COMPETENCIES.json").read_text(encoding="utf-8"))
    assert len(catalog) == len({skill["id"] for skill in catalog}) == 48
    for skill in catalog:
        assert skill["priority"] in ("P0", "P1", "P2") and skill["evidence"] and skill["name"]
        assert skill["days"] and all((day, "H1") in hour_bounds for day in skill["days"]), skill
    for day in range(1, 46):
        body = lesson(day).read_text(encoding="utf-8")
        practice = re.findall(
            r"(?m)^## AI engineering practice\n\n\*\*(H[1-4]) · (Learning mode|Delivery mode|Closed book)\.\*\* .+",
            body,
        )
        assert len(practice) == 1 and (day, practice[0][0]) in hour_bounds, lesson(day)
    print("45 existing study blocks with AI practice and 48 evidence-gated competencies")


def check_senior_rounds(hour_bounds):
    rounds = json.loads((ROOT / "curriculum/SENIOR_ROUNDS.json").read_text(encoding="utf-8"))
    ids = {item["id"] for item in rounds}
    assert len(rounds) == len(ids) == 21
    by_hour = {}
    for item in rounds:
        key = item["day"], item["block"]
        start, end = item["start"], item["start"] + item["minutes"]
        assert 0 <= start < end <= 60 and start in hour_bounds[key] and end in hour_bounds[key], item
        assert len(item["rubric"]) == len(set(item["rubric"])) == 6 and item["critical"], item
        assert item["competencies"] and item["deliverable"]
        lesson_link = f"../SENIOR_ROUNDS.md#{item['id']}"
        assert lesson_link in lesson(item["day"]).read_text(encoding="utf-8"), item
        intervals = by_hour.setdefault(key, [])
        assert all(end <= left or start >= right for left, right in intervals), item
        intervals.append((start, end))
    supplemental = sorted(LEARNER_TESTS.rglob("Senior*ExerciseTest.java"))
    assert len(supplemental) == 2
    for trial in supplemental:
        assert trial.read_bytes() == (REFERENCE_TESTS / trial.relative_to(LEARNER_TESTS)).read_bytes(), trial
    print(f"{len(rounds)} senior rounds, {sum(item['minutes'] for item in rounds)} minutes inside scheduled hours, "
          f"{len(supplemental)} matching supplemental suites")

def local_links():
    count = 0
    study_count = 0
    missing_checkouts = set()
    for file in markdown_files():
        doc = file.read_text(encoding="utf-8")
        for target in re.findall(r"\]\(([^)\s]+)\)", doc):
            if "://" in target or target.startswith("mailto:"):
                continue
            if study := STUDY_SOURCE.fullmatch(target):
                dest, line = study_source(ROOT, target)
                checkout = ROOT.parent / "TechStudyNotes" / study["repo"]
                if checkout.is_dir():
                    assert dest.is_file(), f"{file.relative_to(ROOT)}: missing {target}"
                    if line is not None:
                        assert line <= len(dest.read_text(encoding="utf-8").splitlines()), target
                    study_count += 1
                else:
                    missing_checkouts.add(study["repo"])
                continue
            path, _, anchor = unquote(target).partition("#")
            dest = (file.parent / path).resolve() if path else file
            assert dest.exists(), f"{file.relative_to(ROOT)}: missing {target}"
            if anchor and dest.is_file() and dest.suffix == ".md":
                heads = re.findall(r"^#+ (.*)", dest.read_text(encoding="utf-8"), re.M)
                slugs = {re.sub(r"[^\w -]", "", h.lower()).replace(" ", "-") for h in heads}
                assert anchor in slugs, f"{file.relative_to(ROOT)}: missing anchor {target}"
            count += 1
    print(f"{count} local Markdown links checked")
    print(f"{study_count} linked Java files checked")
    if missing_checkouts:
        print(f"Optional sibling checkouts unavailable: {', '.join(sorted(missing_checkouts))}")

def markdown_files():
    for directory, subdirectories, files in os.walk(ROOT):
        subdirectories[:] = sorted(set(subdirectories) - GENERATED)
        for name in files:
            if name.endswith(".md"):
                yield Path(directory) / name

def verify_red(day):
    report = ROOT / "target" / "surefire-reports"
    reports = list(report.glob(f"TEST-*Day{day}ExerciseTest.xml"))
    assert len(reports) == 1, f"Missing or repeated report for Day {day}"
    suite = ElementTree.parse(reports[0]).getroot()
    cases = suite.findall("testcase")
    assert cases and all(case.find("skipped") is None for case in cases)
    for case in cases:
        issue = case.find("error")
        if issue is None:
            issue = case.find("failure")
        assert issue is not None, f"Unexpected passing case: {case.get('name')}"
        detail = (issue.text or "") + " " + issue.get("message", "")
        assert re.search(r"UnsupportedOperationException.*Day \d{2}", detail), detail
    print(f"Day {day} is red for {len(cases)} known starter TODO cases")

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--expected-red", nargs="*")
    args = parser.parse_args()
    check_timetable()
    local_links()
    if args.expected_red is not None:
        for day in (args.expected_red or [f"{number:02d}" for number in range(1, 46)]):
            verify_red(day)
