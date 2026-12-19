# TradingLab study dashboard

Start from the repository root in PowerShell. Python 3.10+ is the only runtime requirement.

```powershell
py -3 scripts/progress_dashboard.py --open
```

Or from WSL, run `python3 scripts/progress_dashboard.py` and open `http://127.0.0.1:8765/` in the Windows browser. If that port is in use, add `--port 8766` and open the URL printed in the terminal. Use Ctrl+C in the dashboard terminal to shut it down.

Use the roadmap’s **Ready**, **Blocked** or **Passed** filters to find a lesson. Select a blocker to see its prerequisites and **Tests and closed-book quiz**. Run the commands for the chosen learner track, answer the existing viva questions from memory and use the normal exit-ticket rubric. The [syllabus](../curriculum/SYLLABUS.md) supplies the prerequisites and target evidence, and each lesson brief supplies the tests and questions.

1. Choose a day on the roadmap and select **Log session**. Enter the actual date, the block and what you did. Select **In progress** if you still have work in that block, or **Finished** when you complete it. The lesson card and log form resume the most recent unfinished scheduled block and show its saved next action. Use **Catch-up** for extra practice. Older session rows retain their evidence and have no inferred completion.
2. Once you have a study session, select **Mark lesson**. Score the six criteria from 0 to 2 and record your evidence. The dashboard marks **Passed** at 9/12 or higher when you confirm that all critical checks passed. It saves incomplete assessments as **Retry needed** with your next step and retains earlier attempts. You can log work or record a retry for a blocked lesson. A lesson pass unlocks downstream lessons when their other prerequisites have also passed. The dashboard uses recorded assessments to update readiness.
3. Use **Refresh progress** after you or the mentor edits [PROGRESS.md](../curriculum/PROGRESS.md) outside the dashboard. The dashboard saves entries as reported. Review evidence with your mentor in chat to verify results.

When logging an exercise, optionally record **Guided attempt**, **Independent attempt**, **Independent pass**, or **Independent transfer**. Include the observed result for each claim and the changed input, assumption, or failure for a transfer. Practice history is separate from the graded lesson pass. At selected checkpoints, open **Tests and closed-book quiz → Design your own test**. The prompts use the existing checkpoint or handoff. [Test-design prompts](../curriculum/ASSESSMENTS.md#design-your-own-test)

Open **Senior rounds** for the timed interviews and practical assessments. Filter by track, expand a round to see its day, duration, prompt and deliverable, then choose **Log attempt**. Enter the round's six marks, evidence and critical-check result. A retry remains in Study log even after a pass. Round scores and daily scores have independent rubrics. Leave **Minutes to add** blank if the round's time is already in a session. [Round briefs and rubrics](../curriculum/SENIOR_ROUNDS.md)

Select a lesson on the roadmap and click **DSA question** to open the exact warm-up, coding prompt and expected outputs for that day. Round-only days point to their scheduled assessment. [Full question bank](../curriculum/DSA.md)

For matching lessons, **Existing Java exercises** shows the blank exercise and JUnit links. Open **Review after your attempt** to compare with the separate implementation. The links open read-only views of Java files in the sibling `TechStudyNotes` checkouts. Edit and run practice in your IDE. From the `Concurrency` checkout, run `.\judge.cmd 09` with the exercise ID you selected. Use the lesson's existing timebox and record the session once.

XP gives 10 points per actual study date and 40 per passed lesson. Extra sessions on the same date still count toward study time. Missing dates leave XP and lessons passed intact. Milestones are computed from recorded sessions and passed lessons.

Open **AI harness** for the selected lesson's practice, the 48-item competency checklist and the productivity scorecard. Save implementation, debugging and explanation evidence together to mark a competency demonstrated (reported). Partial attempts stay in the evidence history. Save baseline and AI-assisted trials with the same pair ID, rubric and check count. The scorecard computes leverage only when both acceptance results clear. Enter token usage and cost only when available. Trial time is excluded from study time and XP.

The server listens on loopback and saves to `curriculum/PROGRESS.md`. Data stays in that file. The dashboard uses no account, external assets or separate database. To test persistence and scoring without touching your progress, run `py -3 -m unittest discover -s scripts -p test_progress_dashboard.py`.
