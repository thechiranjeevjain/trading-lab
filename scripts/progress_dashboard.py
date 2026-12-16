"""Serve the local TradingLab progress dashboard using only Python's standard library."""
import argparse
from datetime import date, datetime, time, timedelta, timezone
import hashlib
from html import escape
from http import HTTPStatus
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import os
from pathlib import Path
import re
import tempfile
from threading import Lock
from urllib.parse import urlsplit
import webbrowser

ROOT = Path(__file__).resolve().parents[1]
IST = timezone(timedelta(hours=5, minutes=30))
EMPTY = "—"
RUBRIC = ("Explain the invariant", "Implement independently", "Verify tests",
          "Reproduce and debug a failure", "Reason about performance", "Defend the design in a viva")
MARKER = ("### Session log", "## Daily status")
ROUND_HEADING = "### Senior round attempts"
ROUND_COLUMNS = ("Actual date (IST)", "Round ID", "Unlogged minutes", "Variant", "Six marks",
                 "Critical check", "Evidence", "Next action")
PHASES = (
    (1, 10, "Venue and FX"), (11, 17, "Concurrency and JVM"), (18, 26, "Storage and integration"),
    (27, 33, "Distributed systems"), (34, 40, "Platform and diagnostics"), (41, 45, "Capstone and mocks"),
)
CONTENT_TYPES = {"index.html": "text/html", "dashboard.css": "text/css", "dashboard.js": "text/javascript"}
STUDY_SOURCE = re.compile(
    r"\.\./\.\./\.\./TechStudyNotes/(?P<repo>Concurrency|Codes/DSA10days)/"
    r"(?P<file>src/(?:main|test)/java/(?:[\w-]+/)*[\w-]+\.java)(?:#L(?P<line>[1-9]\d*))?"
)


def study_source(root, target):
    match = STUDY_SOURCE.fullmatch(target)
    if match is None:
        raise ValueError(f"Invalid study link: {target}")
    checkout = root.parent / "TechStudyNotes" / match["repo"]
    source = (checkout / match["file"]).resolve()
    if not source.is_relative_to(checkout.resolve()):
        raise ValueError(f"Study link leaves its checkout: {target}")
    return source, int(match["line"]) if match["line"] else None


def read_study_links(doc, day):
    section = re.search(r"(?ms)^## Existing Java exercises\n+(.*?)(?=^## |\Z)", doc)
    if section is None:
        return {"usage": "", "practice": [], "review": []}
    before, _, review = section[1].partition("<details>")
    usage = before.split("\n\n", 1)[0]
    groups = {"usage": usage}
    index = 0
    for group, snippet, checkout in (("practice", before, "Concurrency"), ("review", review, "Codes/DSA10days")):
        groups[group] = []
        for row in re.findall(r"(?m)^- (.+)$", snippet):
            links = []
            for label, target in re.findall(r"\[([^\]]+)\]\(([^)\s]+)\)", row):
                source = STUDY_SOURCE.fullmatch(target)
                if source is None or source["repo"] != checkout:
                    raise ValueError(f"Invalid study link on Day {day:02d}: {target}")
                index += 1
                fragment = f"#L{source['line']}" if source["line"] else ""
                links.append({"label": label, "target": target, "href": f"/study-source/{day:02d}/{index}{fragment}"})
            if not links:
                raise ValueError(f"Missing study link on Day {day:02d}: {row}")
            groups[group].append(links)
    return groups


class Conflict(ValueError):
    """The tracker was edited since the dashboard last read it."""


def today_ist():
    return datetime.now(IST).date()


def cells(line):
    fields = [""]
    for token in re.findall(r"\\[\\|]|\||[^|\\]+|\\", line.strip()[1:-1]):
        if token == "|":
            fields.append("")
        else:
            fields[-1] += token[1:] if token.startswith("\\") and len(token) == 2 else token
    return [field.strip() for field in fields]


def row(fields):
    encoded = [str(field).replace("\\", "\\\\").replace("|", r"\|") for field in fields]
    return "| " + " | ".join(encoded) + " |"


def table(lines, heading, column_count):
    anchor = lines.index(heading) + 1
    start = next((i for i in range(anchor, len(lines)) if lines[i].startswith("|")), None)
    if start is None or any(line.startswith("#") for line in lines[anchor:start]):
        raise ValueError(f"Could not find the table below {heading}")
    if start + 1 == len(lines) or not lines[start + 1].startswith("|---"):
        raise ValueError(f"Missing table separator below {heading}")
    end = start + 2
    entries = []
    while end < len(lines) and lines[end].startswith("|"):
        entry = cells(lines[end])
        if len(entry) != column_count:
            raise ValueError(f"Unexpected table columns on line {end + 1}")
        entries.append(entry)
        end += 1
    return start + 2, end, entries


def field(data, key, limit=400, required=False):
    value = data.get(key, "")
    if not isinstance(value, str):
        raise ValueError(f"{key.capitalize()} must be text.")
    value = " ".join(value.split())
    if (required and not value) or len(value) > limit:
        raise ValueError(f"Enter {key} using at most {limit} characters.")
    return value


def actual_date(value):
    try:
        parsed = date.fromisoformat(value)
    except ValueError:
        raise ValueError("Enter an actual date in YYYY-MM-DD format.") from None
    if parsed.isoformat() != value or parsed > today_ist():
        raise ValueError("Enter today's date or an earlier date in IST.")
    return parsed


def clock_range(data):
    start, end = field(data, "start", 5), field(data, "end", 5)
    if not start and not end:
        return EMPTY
    if any(not re.fullmatch(r"\d{2}:\d{2}", value) for value in (start, end)):
        raise ValueError("Enter both start and end times, or leave them blank.")
    try:
        a, b = time.fromisoformat(start), time.fromisoformat(end)
    except ValueError:
        raise ValueError("Enter valid start and end times in IST.") from None
    if a >= b:
        raise ValueError("End time must be later than start time. Log midnight-spanning work in two blocks.")
    return f"{start}–{end}"

def study_minutes(data):
    minutes = data.get("minutes")
    if minutes is not None and (type(minutes) is not int or not 1 <= minutes <= 1440):
        raise ValueError("Enter 1 to 1440 study minutes, or leave minutes blank.")
    return minutes or EMPTY


def assessment(data):
    marks = data.get("marks")
    if not isinstance(marks, list) or len(marks) != 6 or any(type(mark) is not int or not 0 <= mark <= 2 for mark in marks):
        raise ValueError("Score all six criteria from 0 to 2.")
    critical = data.get("critical")
    if type(critical) is not bool:
        raise ValueError("Record whether all critical checks passed.")
    evidence = field(data, "evidence", required=True)
    followup = field(data, "next", 200)
    passed = sum(marks) >= 9 and critical
    if not passed and not followup:
        raise ValueError("Record one next step for the retry.")
    return marks, critical, passed, evidence, followup


def mark_activity(day, recorded):
    if day[2] == EMPTY or recorded > day[2]:
        day[2] = recorded
    if day[4] == "Pending":
        day[4] = "In progress"


class Tracker:
    def __init__(self, path):
        self.path = path
        self.lock = Lock()
        self.lessons = [self.read_lesson(path.parent, number) for number in range(1, 46)]
        round_plan = json.loads((path.parent / "SENIOR_ROUNDS.json").read_text(encoding="utf-8"))
        self.rounds = {round_["id"]: round_ for round_ in round_plan}

    @staticmethod
    def read_lesson(curriculum, number):
        source = curriculum / f"day-{number:02d}" / "README.md"
        doc = source.read_text(encoding="utf-8")
        title = doc.splitlines()[0].split(" — ")[-1]
        hours = re.findall(r"^\| (H\d) \| ([^|]+) \| ([^|]+) \|", doc, re.M)
        return {"title": title, "hours": [{"block": block, "time": when.strip(), "task": task.strip()}
                                        for block, when, task in hours],
                "studyLinks": read_study_links(doc, number)}

    def read(self):
        data = self.path.read_bytes()
        lines = data.decode("utf-8").splitlines()
        logs = table(lines, MARKER[0], 7)
        days = table(lines, MARKER[1], 8)
        if len(days[2]) != 45 or any(
            match_day[:4] != f"[{num:02d}]" for num, (match_day, *_) in enumerate(days[2], 1)
        ):
            raise ValueError("The daily status table must contain Days 01–45 in order.")
        senior = table(lines, ROUND_HEADING, len(ROUND_COLUMNS)) if ROUND_HEADING in lines else None
        return hashlib.sha256(data).hexdigest(), lines, logs, days, senior

    def round_attempts(self, saved_rows):
        attempts = []
        for recorded, round_id, minutes, variant, values, critical, evidence, followup in saved_rows:
            round_ = self.rounds.get(round_id)
            if round_ is None or not re.fullmatch(r"[0-2](?:,[0-2]){5}", values) or critical not in ("Passed", "Open"):
                raise ValueError(f"Invalid senior attempt entry for {round_id}.")
            marks = [int(mark) for mark in values.split(",")]
            score = sum(marks)
            passed = score >= 9 and critical == "Passed"
            attempts.append({"date": recorded, "id": round_id, "day": round_["day"], "title": round_["title"],
                             "minutes": minutes, "variant": variant, "marks": marks, "critical": critical,
                             "score": score, "status": "Passed" if passed else "Retry needed",
                             "evidence": evidence, "next": followup})
        return attempts

    def snapshot(self):
        revision, _, logs, days, senior = self.read()
        day_data = [
            {**lesson, "day": i, "planned": entry[1], "last": entry[2], "passed": entry[3],
             "status": entry[4], "score": entry[5], "evidence": entry[6], "next": entry[7]}
            for i, (lesson, entry) in enumerate(zip(self.lessons, days[2], strict=True), 1)
        ]
        sessions = [
            dict(zip(("date", "time", "minutes", "block", "activity", "evidence", "next"), entry, strict=True))
            for entry in logs[2]
        ]
        attempts = self.round_attempts(senior[2] if senior else [])
        rounds = []
        for round_ in self.rounds.values():
            history = [attempt for attempt in attempts if attempt["id"] == round_["id"]]
            cleared = any(attempt["status"] == "Passed" for attempt in history)
            day = day_data[round_["day"] - 1]
            status = "Passed" if cleared else "Retry needed" if history else "Pending"
            block = next(hour for hour in day["hours"] if hour["block"] == round_["block"])
            opening = datetime.combine(date.fromisoformat(day["planned"]), time.fromisoformat(block["time"].split("–")[0]))
            starts = opening + timedelta(minutes=round_["start"])
            ends = starts + timedelta(minutes=round_["minutes"])
            rounds.append({**round_, "status": status, "attempts": len(history),
                           "latest": history[-1] if history else None, "planned": day["planned"],
                           "time": f"{starts:%H:%M}–{ends:%H:%M}"})
        return {"revision": revision, "today": today_ist().isoformat(), "phases": PHASES,
                "rubric": RUBRIC, "days": day_data, "sessions": sessions,
                "rounds": rounds, "roundAttempts": attempts}

    def save(self, action, data):
        if action == "round":
            return self.save_round(data)
        with self.lock:
            revision, lines, logs, days, senior = self.read()
            if data.get("revision") != revision:
                raise Conflict("Progress changed since this dashboard was loaded. Refresh and try again.")
            selected = data.get("day")
            if type(selected) is not int or not 1 <= selected <= 45:
                raise ValueError("Select a study day.")
            day = days[2][selected - 1]
            recorded = actual_date(field(data, "date", 10, required=True)).isoformat()
            prefix = f"Day {selected:02d}"
            if action == "session":
                block = field(data, "block", 12, required=True)
                if block not in {hour["block"] for hour in self.lessons[selected - 1]["hours"]} | {"Catch-up"}:
                    raise ValueError("Select one of this day's study blocks.")
                minutes = study_minutes(data)
                activity = field(data, "activity", required=True)
                evidence = field(data, "evidence")
                followup = field(data, "next", 200)
                entry = [recorded, clock_range(data), minutes, f"{prefix} · {block}", activity,
                         f"Reported · {evidence}" if evidence else "Reported", followup or EMPTY]
                if day[2] == EMPTY or recorded >= day[2]:
                    if evidence:
                        day[6] = entry[5]
                    if followup:
                        day[7] = followup
            else:
                if day[4] == "Passed":
                    raise ValueError("This day already passed. Log follow-up practice as a study session.")
                earlier = [item for item in logs[2] if item[3].startswith(f"{prefix} · ")
                           and not item[3].endswith(" · Assessment")]
                round_days = [item["date"] for item in self.round_attempts(senior[2] if senior else [])
                              if item["day"] == selected]
                dates = [item[0] for item in earlier] + round_days
                if not dates:
                    raise ValueError("Log a study session for this day before marking it.")
                if recorded < min(dates):
                    raise ValueError("The assessment date must be on or after the first study session.")
                marks, critical, passed, evidence, followup = assessment(data)
                score = sum(marks)
                previous_assessments = [item[0] for item in logs[2] if item[3] == f"{prefix} · Assessment"]
                if previous_assessments and recorded < max(previous_assessments):
                    raise ValueError("Use a date on or after the previous assessment.")
                day[3:8] = [recorded if passed else EMPTY, "Passed" if passed else "Retry needed",
                            str(score), f"Reported · {evidence}", followup or EMPTY]
                scores = ", ".join(f"{criterion} {mark}/2" for criterion, mark in zip(RUBRIC, marks, strict=True))
                checks = "critical checks passed" if critical else "critical checks open"
                entry = [recorded, EMPTY, EMPTY, f"{prefix} · Assessment", f"{score}/12 · {scores} · {checks}",
                         day[6], followup or EMPTY]

            mark_activity(day, recorded)
            lines[days[0] + selected - 1] = row(day)
            insert_at = next((logs[0] + i for i, item in enumerate(logs[2]) if item[0] > recorded or (
                item[0] == recorded and item[1] != EMPTY and entry[1] != EMPTY and item[1] > entry[1]
            )), logs[1])
            lines.insert(insert_at, row(entry))
            self.write(lines, revision)
            return self.snapshot()

    def save_round(self, data):
        with self.lock:
            revision, lines, _, days, senior = self.read()
            if data.get("revision") != revision:
                raise Conflict("Progress changed since this dashboard was loaded. Refresh and try again.")
            round_id = field(data, "round", 70, required=True)
            round_ = self.rounds.get(round_id)
            if round_ is None:
                raise ValueError("Select a scheduled senior round.")
            variant = field(data, "variant", 80)
            if variant not in round_.get("variants", [""]):
                raise ValueError("Choose a round variant.")
            recorded = actual_date(field(data, "date", 10, required=True)).isoformat()
            marks, critical, _, evidence, followup = assessment(data)
            selected = round_["day"]
            day = days[2][selected - 1]
            mark_activity(day, recorded)
            lines[days[0] + selected - 1] = row(day)
            if senior is None:
                lines.extend(["", ROUND_HEADING, "", row(ROUND_COLUMNS), "|" + "---|" * len(ROUND_COLUMNS)])
                senior = (len(lines), len(lines), [])
            insert_at = next((senior[0] + i for i, item in enumerate(senior[2]) if item[0] > recorded), senior[1])
            lines.insert(insert_at, row([recorded, round_id, study_minutes(data), variant or EMPTY,
                                        ",".join(map(str, marks)), "Passed" if critical else "Open",
                                        f"Reported · {evidence}", followup or EMPTY]))
            self.write(lines, revision)
            return self.snapshot()

    def write(self, lines, revision):
        with tempfile.NamedTemporaryFile(mode="w", encoding="utf-8", newline="\n",
                                         dir=self.path.parent, prefix=".progress-", delete=False) as staged:
            temporary = Path(staged.name)
            staged.write("\n".join(lines) + "\n")
        try:
            if hashlib.sha256(self.path.read_bytes()).hexdigest() != revision:
                raise Conflict("Progress was edited while saving. Refresh and try again.")
            os.replace(temporary, self.path)
        finally:
            temporary.unlink(missing_ok=True)


def create_server(root=ROOT, port=8765):
    tracker = Tracker(root / "curriculum" / "PROGRESS.md")
    tracker.snapshot()

    class Handler(BaseHTTPRequestHandler):
        def respond(self, status, payload, content_type):
            self.send_response(status)
            self.send_header("Content-Type", f"{content_type}; charset=utf-8")
            self.send_header("Content-Length", str(len(payload)))
            self.send_header("Cache-Control", "no-store")
            self.send_header("X-Content-Type-Options", "nosniff")
            self.send_header("Content-Security-Policy",
                             "default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self'; "
                             "form-action 'self'; base-uri 'none'; frame-ancestors 'none'")
            self.end_headers()
            self.wfile.write(payload)

        def json_reply(self, status, body):
            self.respond(status, json.dumps(body, ensure_ascii=False).encode("utf-8"), "application/json")

        def same_host(self):
            return self.headers.get("Host") == f"127.0.0.1:{self.server.server_port}"

        def do_GET(self):
            if not self.same_host():
                return self.json_reply(HTTPStatus.FORBIDDEN, {"error": "Use the dashboard's loopback URL."})
            path = urlsplit(self.path).path
            if path == "/api/progress":
                try:
                    return self.json_reply(HTTPStatus.OK, tracker.snapshot())
                except (ValueError, OSError) as failure:
                    return self.json_reply(HTTPStatus.INTERNAL_SERVER_ERROR, {"error": str(failure)})
            asset = "index.html" if path == "/" else path.removeprefix("/")
            if asset in CONTENT_TYPES:
                content = (root / "dashboard" / asset).read_bytes()
                return self.respond(HTTPStatus.OK, content, CONTENT_TYPES[asset])
            lesson = re.fullmatch(r"/lesson/(0[1-9]|[1-3]\d|4[0-5])", path)
            if lesson:
                content = (root / "curriculum" / f"day-{lesson[1]}" / "README.md").read_bytes()
                return self.respond(HTTPStatus.OK, content, "text/plain")
            study = re.fullmatch(r"/study-source/(0[1-9]|[1-3]\d|4[0-5])/([1-9]\d{0,2})", path)
            if study:
                links = tracker.lessons[int(study[1]) - 1]["studyLinks"]
                items = [item for group in ("practice", "review") for row in links[group] for item in row]
                index = int(study[2]) - 1
                if index < len(items):
                    return self.study_page(items[index])
            drill = re.fullmatch(r"/dsa(?:/(0[1-9]|[1-3]\d|4[0-5]))?", path)
            if drill:
                questions = (root / "curriculum" / "DSA.md").read_text(encoding="utf-8")
                if drill[1] is None:
                    return self.respond(HTTPStatus.OK, questions.encode("utf-8"), "text/plain")
                question = re.search(rf"^## Day {drill[1]} — .*?(?=^## Day \d{{2}} — |\Z)", questions, re.M | re.S)
                if question:
                    return self.respond(HTTPStatus.OK, question[0].encode("utf-8"), "text/plain")
            if path == "/senior-rounds":
                content = (root / "curriculum" / "SENIOR_ROUNDS.md").read_bytes()
                return self.respond(HTTPStatus.OK, content, "text/plain")
            return self.json_reply(HTTPStatus.NOT_FOUND, {"error": "Page not found."})

        def study_page(self, item):
            try:
                source, _ = study_source(root, item["target"])
                lines = source.read_text(encoding="utf-8").splitlines()
            except (ValueError, OSError):
                return self.json_reply(HTTPStatus.NOT_FOUND, {"error": "The linked Java file is unavailable."})
            title = escape(item["label"])
            code = "\n".join(f'<span id="L{number}">{escape(line)}</span>' for number, line in enumerate(lines, 1))
            page = f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title} · TradingLab</title><link rel="stylesheet" href="/dashboard.css"></head>
<body><main class="shell source-page"><h1>{title}</h1>
<p><code>{escape(str(source))}</code></p><pre><code>{code}</code></pre></main></body></html>"""
            return self.respond(HTTPStatus.OK, page.encode("utf-8"), "text/html")

        def do_POST(self):
            origin = f"http://127.0.0.1:{self.server.server_port}"
            if not self.same_host() or self.headers.get("Origin") != origin or self.headers.get("X-TradingLab-Client") != "dashboard":
                return self.json_reply(HTTPStatus.FORBIDDEN, {"error": "Open the local dashboard to edit progress."})
            path = urlsplit(self.path).path
            if path not in {"/api/session", "/api/assessment", "/api/round"}:
                return self.json_reply(HTTPStatus.NOT_FOUND, {"error": "Action not found."})
            if self.headers.get_content_type() != "application/json":
                return self.json_reply(HTTPStatus.UNSUPPORTED_MEDIA_TYPE, {"error": "Send JSON."})
            try:
                size = int(self.headers.get("Content-Length", "0"))
                if not 0 < size <= 8192:
                    raise ValueError("Invalid request size.")
                data = json.loads(self.rfile.read(size))
                if not isinstance(data, dict):
                    raise ValueError("Send a JSON object.")
                result = tracker.save(path.removeprefix("/api/"), data)
            except Conflict as changed:
                return self.json_reply(HTTPStatus.CONFLICT, {"error": str(changed)})
            except (ValueError, RecursionError) as invalid:
                return self.json_reply(HTTPStatus.BAD_REQUEST, {"error": str(invalid)})
            except OSError:
                return self.json_reply(HTTPStatus.INTERNAL_SERVER_ERROR, {"error": "The tracker could not be saved."})
            return self.json_reply(HTTPStatus.OK, result)

    return ThreadingHTTPServer(("127.0.0.1", port), Handler)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8765)
    parser.add_argument("--open", action="store_true", help="open the dashboard in your default browser")
    args = parser.parse_args()
    try:
        server = create_server(port=args.port)
    except (OSError, ValueError) as unavailable:
        parser.exit(2, f"Could not start the dashboard: {unavailable}\n")
    url = f"http://127.0.0.1:{server.server_port}/"
    print(f"TradingLab dashboard · {url}", flush=True)
    if args.open:
        webbrowser.open(url)
    try:
        with server:
            server.serve_forever()
    except KeyboardInterrupt:
        pass


if __name__ == "__main__":
    main()
