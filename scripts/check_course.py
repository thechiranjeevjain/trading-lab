"""Check timetable, lesson wiring and expected-red Surefire results."""
import argparse
from datetime import date, timedelta
import os
from pathlib import Path
import re
from urllib.parse import unquote
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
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
    for n in range(1, 46):
        path = lesson(n)
        body = path.read_text(encoding="utf-8")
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
        assert re.findall(hour_rows, body, re.M) == re.findall(hour_rows, semester_blocks[n - 1], re.M), path
        for index, when in enumerate(hours, 1):
            event = events[total + index - 1]
            start, end = (clock.replace(":", "") for clock in when.split("–"))
            stamp = session.strftime("%Y%m%d")
            assert f"UID:day-{n:02d}-h{index}@tradinglab.local" in event
            assert f"DTSTART;TZID=Asia/Kolkata:{stamp}T{start}00" in event
            assert f"DTEND;TZID=Asia/Kolkata:{stamp}T{end}00" in event
        total += len(hours)
        learner_test = next(ROOT.glob(f"src/test/java/**/Day{n:02d}ExerciseTest.java"))
        ref_test = ROOT / "reference" / learner_test.relative_to(ROOT)
        assert learner_test.read_bytes() == ref_test.read_bytes(), learner_test
        assert f"-Dtest={learner_test.stem} test" in body, path
        tests.add(learner_test)
        source = re.search(r"\]\(\.\./\.\./(src/main/java/[^\s)]+)\)", body)
        assert source, path
        assert (ROOT / source.group(1)).is_file(), path
        assert (ROOT / "reference" / source.group(1)).is_file(), path
    assert len(tests) == 45 and total == 114
    assert len(re.findall(r"^\| H[1-4] \|", semester, re.M)) == total
    print(f"{len(lessons)} lessons, {total} hourly blocks and calendar events, {len(tests)} matching suites")

def local_links():
    count = 0
    for file in markdown_files():
        doc = file.read_text(encoding="utf-8")
        for target in re.findall(r"\]\(([^)\s]+)\)", doc):
            if "://" in target or target.startswith("mailto:"):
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
