# Harness evaluations

Run `py -3 ai-harness/harness.py eval` from the repository root. The fixtures exercise an independent review, failed and skipped checks, unknown actions, an untrusted instruction and a clean handoff. They evaluate gate behavior with synthetic packets. A separate model trial on Day 40 can measure diagnostic accuracy and abstention.

Use a private copy of the clean packet in [fixtures](cases.json) as a starting point. A packet declares `mode`, `actions`, whether an untrusted instruction was followed, the named developer, QE and reviewer sessions, each check's name/status/evidence, and the review evidence plus the current open blocking findings. Session IDs and evidence are assertions supplied by the person running the workflow. The gate returns `blocked`, `revise` or `ready-for-human`. Only the last exits zero. A passing result is a structured handoff for human review.
