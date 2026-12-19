# TradingLab study index

Open this file when you sit down to study. The course has **45 lessons and 114 planned hours**. Use the dashboard to pick up from your recorded progress and the daily brief to run the session.

## What you are training

The primary goal is to become a better engineer. Practise turning an unclear problem into a precise contract, making a prediction, choosing a small safe change, and showing evidence that it works. Interview practice gives you a chance to explain those decisions under time pressure.

Start each exercise with three short notes in your own words. **What must always be true? What is the simplest change I can make? What observation would make me change my mind?** Use the lesson’s existing planning minutes. In the practical block, run the smallest case that can prove your prediction wrong. Ask for a single hint if you get stuck, then decide what to try next yourself. [First-principles questions](docs/learning/README.md#five-questions-from-first-principles)

## Start or resume

From `G:\trading-lab` in PowerShell, start the dashboard.

```powershell
py -3 scripts/progress_dashboard.py --open
```

If it is already running, open the [local dashboard](http://127.0.0.1:8765/). For a new start, open the [setup guide](docs/runbooks/SETUP.md) and [Day 01](curriculum/day-01/README.md). For a returning session, pick your current lesson or filter the roadmap to **Ready**. Select a **Blocked** lesson to see which prerequisite passes it needs. [Dashboard guide](frontend/README.md)

## Follow one study block

1. **Open the lesson brief.** Find the current hour and its minute marks. Check what you should be able to show at the end. [Hour-by-hour timetable](curriculum/SEMESTER.md)
2. **Try from memory.** Draw the inputs, expected outcome, and one failure case. Use the scheduled DSA question and read the named reference section when you need one hint. [DSA questions](curriculum/DSA.md) · [Reading map](docs/READINGS.md)
3. **Build and test.** Edit the learner file named in the brief. Run its exact acceptance command from the repository root. The dashboard’s **Tests and closed-book quiz** section shows the learner commands and viva questions for the selected lesson. Keep the separate `reference/` solutions closed until after your attempt or assessment.
4. **Log what happened.** Use **Log session** with the actual date, minutes, command or observed result, and one next action. Mark the block **In progress** when you plan to resume it and **Finished** when you complete it. Use the optional practice outcome to distinguish a guided attempt from a result you obtained independently. For a material engineering trial, keep your prediction, observed failure or success, and what you learned. [Progress record](curriculum/PROGRESS.md) · [Engineering journal](docs/engineering-journal/README.md)
5. **Check readiness for the next lesson.** Use **Mark lesson** after the exit ticket. A pass requires **9/12 or more and all critical checks**. For a retry, record the original evidence and one concrete follow-up. [Daily rubric](curriculum/ASSESSMENTS.md#rubrics-and-remediation)

## Check what transferred

Use one follow-up in the existing viva or checkpoint. Change one condition and predict the outcome before going back to your code. On Day 01, keep both input values positive but choose values whose product exceeds the representable range. On Day 11, change an empty-queue wait into a close while a worker is waiting. On Day 41, move the crash from after commit to before commit and identify what evidence would settle the retry outcome. Record your prediction, what actually happened, and why you revised your approach. [Day 01 contract](curriculum/day-01/README.md#assignment-and-acceptance) · [Day 11](curriculum/day-11/README.md) · [Day 41](curriculum/day-41/README.md)

Use the [test-design prompts](curriculum/ASSESSMENTS.md#design-your-own-test) inside the existing checkpoints. Look for progress in what you can now decide unaided, what failure you can reproduce, and what another engineer can verify from your test or note. Keep the existing exit-ticket rubric and mark observed results in the tracker. [Engineering journal](docs/engineering-journal/README.md) · [Progress record](curriculum/PROGRESS.md)

## Find any lesson

The [syllabus](curriculum/SYLLABUS.md) links all 45 briefs and shows the prerequisites, planned dates, study windows, and hands-on evidence. The [timetable](curriculum/SEMESTER.md) gives the activity and minute marks for each hour.

| Lessons | Follow this branch |
| --- | --- |
| 01–10 | [Exchange and bank FX](curriculum/SYLLABUS.md#exchange-and-bank-fx) |
| 11–17 | [Java concurrency and latency](curriculum/SYLLABUS.md#java-concurrency-and-latency) |
| 18–23 | [Durability and restore](curriculum/SYLLABUS.md#durability-and-restore) |
| 24–30 | [Packaging, connectivity and failover](curriculum/SYLLABUS.md#packaging-connectivity-and-failover) |
| 31–40 | [Runtime, delivery and operations](curriculum/SYLLABUS.md#runtime-delivery-and-operations) |
| 41–45 | [Integration and senior assessments](curriculum/SYLLABUS.md#integration-and-senior-assessments) |

## Open when needed

| What you need now | Open |
| --- | --- |
| Understand a concept from first principles or draw the flow | [Concept companions and diagrams](docs/learning/README.md) · [Technology chronology](docs/learning/HISTORY.md) |
| Check a pricing formula, currency unit, or hedge sign | [TradingLab FX maths](docs/glossary/FX_MATH.md) |
| Find a course, video, or official specification | [Course and video shelf](docs/READINGS.md#course-and-video-shelf) |
| Run the integrated crash and replay exercise | [Day 41 capstone](curriculum/day-41/README.md) · [Local integration runbook](docs/runbooks/INTEGRATIONS.md) |
| Prepare for a scored interview round | [Senior rounds and rubrics](curriculum/SENIOR_ROUNDS.md) · [Competency matrix](curriculum/SKILL_MATRIX.md) |
| Turn the labs into interview evidence and a first-90-days plan | [Interview and team performance playbook](docs/interviews/INTERVIEW_TO_TEAM.md) |
| Use AI for hints, review, or a scheduled comparison | [AI engineering harness](ai-harness/README.md) |
| Review a separate implementation after your attempt | [Reference build guide](reference/README.md) |
| Navigate source folders or inspect project validation | [Repository README](README.md) · [Validation evidence](VALIDATION.md) |
