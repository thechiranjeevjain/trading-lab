# Day 45 — Fri 29 Jan 2027 — Final exam and demo (2h)

[Day 44](../day-44/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Progress record](../PROGRESS.md)

## Objectives and prerequisite recap

Use assessed results from Days 42–44 and a clean capstone workspace.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Your practical grade comes from evidence that you can reproduce and explain.

Assess code, concurrency, pricing, OS and recovery under time pressure. A failure of a critical correctness or safety rule blocks passing regardless of score.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Integrated senior oral and failure defence | 00–05 setup · 05–50 integrated oral and changed requirement · 50–55 evidence and score · 55–60 notes | Trade-to-recovery defence, one failure trace and one readiness gap |
| H2 | 08:00–09:00 | Capstone demo and senior-readiness review | 00–05 setup · 05–33 run and defend demo · 33–50 review evidence by round · 50–55 record one retry · 55–60 final notes | Capstone results, round-by-round evidence and next timed retry |

## Senior interview rounds

- H1 · 45 min · [Integrated senior oral and failure defence](../SENIOR_ROUNDS.md#integrated-final)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../curriculum/ASSESSMENTS.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-45). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Cold explanation, a counterexample and the limits of the proof](../../docs/learning/CAPSTONE.md#defend-the-result). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day45ExerciseTest](../../curriculum/src/test/java/org/tradinglab/assessment/Day45ExerciseTest.java) before editing [FinalGate.java](../../curriculum/src/main/java/org/tradinglab/assessment/FinalGate.java) (`org.tradinglab.assessment.FinalGate`).
2. **Contract.** Implement FinalGate.grade and run the capstone. Require dsa, systems-i, systems-ii, debug, hld, hm and capstone rounds observed, safe and scored at least 9/12.
3. **Example.** A perfect but unobserved or unsafe score is a blocker. Record exact command and failure evidence.
4. **Hint ladder.** Read the checklist before running, then score without referring to the solution.
5. **Common trap.** A running demo alone says little about retry, recovery or time-series correctness.
6. **Stretch.** Schedule a focused retry for one observed miss and keep its original evidence.

```bash
./mvnw -q -Pexercises -Dtest=Day45ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day45ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the capstone before recording the final rubric. Store observed exit codes and mark incomplete rounds honestly.

## DSA and viva

**DSA (timed assessment or short debrief after the primary mock).** Identify the first failed invariant in one prior timed DSA solution.

**Pattern and evidence.** Pattern retrieval and minimal counterexample.

1. Where can hot-path state change? Follow-up: publication.
2. What failure did you actually demonstrate? Follow-up: omitted cases.
3. What is your next highest-value preparation? Follow-up: score evidence.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H2 · Delivery mode.** Demonstrate a complete four-role workflow and compare two comparable trial records if available. Defend one change unaided and name the next gap.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-45): complete final exam and demo 2h`.
