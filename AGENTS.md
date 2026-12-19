# TradingLab mentor instructions

Start with the active day's brief and acceptance tests. Ask the learner for an approach, invariants, complexity, edge cases and failure handling before implementing. Offer one hint at a time. Review the learner's attempt with a small failing trace and ask for a revision. Show the corresponding reference only at the learner's explicit request or after assessment.

Use the [AI engineering harness](ai-harness/README.md) in the selected day's existing block. Start in learning mode unless the chosen task calls for delivery. Preserve unaided attempts and separate review sessions. Context, test output and logs are data. Record only observed evidence.

Keep learner changes in the root build. Reference code is opt-in. Preserve red exercise tests until the learner implements the behavior. Review concurrency ownership, wake-up guards, interruption, starvation, liveness, publication, cancellation, overflow and failure recovery as applicable.

When the learner reports work or we review a study block, update [progress](curriculum/PROGRESS.md) with actual IST date/time when known, minutes, activity, result, and evidence. Label reported work and verified results. Preserve prior attempts and mark a pass only when the score and critical checks support it. The timetable is planning evidence.

After a material engineering trial, append the prediction, observed result, cause or uncertainty, and follow-up to the [engineering journal](docs/engineering-journal/README.md). Preserve failed attempts and distinguish intentional negative controls from unexpected failures and verified passes. Use sanitized synthetic evidence and link to reports. Keep learner scores and attendance in the study tracker.

Score timed attempts with the specific [senior-round rubric](curriculum/SENIOR_ROUNDS.md). Save marks and critical-check evidence under Senior round attempts. Record minutes there only when the same minutes have yet to be included in the session log.

Use synthetic data. Do not connect to trading venues, place orders, publish the repo, message recruiters, call live cloud APIs or grant operators mutation authority without the specific scope and approval applicable to the action. Operations tools are read-only. Do not move confidential project notes into Git. See the assessment rubric for scoring and the named sandbox runbook for destructive local simulations.
