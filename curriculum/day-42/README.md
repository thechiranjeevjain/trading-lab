# Day 42 — Tue 26 Jan 2027 — Timed system coding (2h)

[Day 41](../day-41/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 43](../day-43/README.md)

## Objectives and prerequisite recap

Start closed-book with a blank exercise method. Reserve 45 minutes per round.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

One round tests dependency ordering. The other tests exact, parallel file copy under failure.

Use the exam as a design-and-code sample. Round one requires cycle detection and stable ready ordering. Round two requires correct offsets, bounded concurrency, checked EOF and safe output publication.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | 45-minute closed-book DAG scheduler or bounded queue + follow-ups | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Round I timer, DAG or queue code and failure case |
| H2 | 20:45–21:45 | 45-minute timed positional copy/snapshot map or RW lock; score correctness, interruptions, complexity | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Round II timer, positional copy or snapshot attempt and interrupt/short-I/O result |

## Senior interview rounds

- H1 · 45 min · [Systems coding I — concurrency](../SENIOR_ROUNDS.md#systems-java)
- H2 · 45 min · [Systems coding II — storage](../SENIOR_ROUNDS.md#systems-storage)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../curriculum/ASSESSMENTS.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-42). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Cold explanation, a counterexample and the limits of the proof](../../docs/learning/CAPSTONE.md#defend-the-result). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day42ExerciseTest](../../curriculum/src/test/java/org/tradinglab/assessment/Day42ExerciseTest.java) before editing [TimedSystems.java](../../curriculum/src/main/java/org/tradinglab/assessment/TimedSystems.java) (`org.tradinglab.assessment.TimedSystems`).
2. **Contract.** Reimplement TimedSystems.schedule and copy independently. Use tests after submitting both attempts. Discuss executor termination and interruptions as follow-ups.
3. **Example.** Schedule a,b,x where x depends on a and b; copy bytes including a partial last chunk and preserve old destination on failure.
4. **Hint ladder.** Before timing, read only the prompt and tests. After the timer, record the smallest failing example.
5. **Common trap.** Pasting known code into the assessment gives no evidence of interview readiness.
6. **Stretch.** Attempt the alternate bounded queue or versioned snapshot-map prompt on a later retry.

```bash
./mvnw -q -Pexercises -Dtest=Day42ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day42ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Use the current file for both 45-minute rounds. Explain interruption, worker limits, and why failure does not publish partial output.

## DSA and viva

**DSA (timed assessment or short debrief after the primary mock).** Trace a bounded k-way merge in the debrief after both 45-minute blocks.

**Pattern and evidence.** Heap and deterministic ties.

1. How do you detect failure without deadlock? Follow-up: blockers.
2. How do you drive short I/O? Follow-up: controlled channels.
3. Where do you put timeout? Follow-up: cleanup guarantee.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Closed book.** Keep the timed system-coding attempt unaided. After the timebox, use QE to find one missed test and record the original result first.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-42): complete timed system coding 2h`.
