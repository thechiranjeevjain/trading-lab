# Day 13 — Mon 28 Dec 2026 — Single writer engine (2h)

[Day 12](../day-12/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 14](../day-14/README.md)

## Objectives and prerequisite recap

Recap queue admission and the difference between submitted and committed work.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

One writer handles queued requests and owns the order of state changes.

Bound backlog and reject at admission. The sequence labels owner execution, so rejected admissions consume no numbers. Return futures without sharing mutable state.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Route concurrent command producers into one event processing thread; state ownership | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Writer ownership and bounded admission trace |
| H2 | 20:45–21:45 | Verify one-writer ownership, queue drill and mentoring story | 00–10 tests · 10–30 DSA · 30–45 write mentoring story · 45–55 viva and commit · 55–60 break | Bounds and ownership tests plus a private mentoring outcome |

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-13). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Ownership, safe publication and the Java Memory Model](../../docs/learning/JVM.md#ownership-and-visibility). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day13ExerciseTest](../../curriculum/src/test/java/org/tradinglab/concurrency/Day13ExerciseTest.java) before editing [SingleWriter.java](../../common/src/main/java/org/tradinglab/concurrency/SingleWriter.java) (`org.tradinglab.concurrency.SingleWriter`).
2. **Contract.** Implement SingleWriter start and accept with one named writer, bounded queue, finish-accepted-work shutdown and explicit rejected execution.
3. **Example.** A blocked first command permits one waiting command at capacity one. A third rejects.
4. **Hint ladder.** Draw the producer-to-owner handoff. Identify where sequence advances and where result publication happens.
5. **Common trap.** CallerRuns would violate single-owner ordering under saturation.
6. **Stretch.** Compare your design against one lock around synchronous mutation.

```bash
./mvnw -q -Pexercises -Dtest=Day13ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day13ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Implement a queue using two stacks.

**Pattern and evidence.** Amortized analysis with an adversarial alternating trace.

1. Which state is safe to read externally? Follow-up: immutable snapshots.
2. When does sequence allocate? Follow-up: cancelled Future.
3. Why is one owner useful? Follow-up: partition capacity limits.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Sketch who owns state and commits each sequence before asking QE to design a bounded-queue negative case.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-13): complete single writer engine 2h`.
