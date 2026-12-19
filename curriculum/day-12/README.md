# Day 12 — Sun 27 Dec 2026 — DAG scheduler and fairness (4h)

[Day 11](../day-11/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 13](../day-13/README.md)

## Objectives and prerequisite recap

Bring your queue/pool model, graph indegrees and missing-dependency rules.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A task starts only once every prerequisite has safely finished.

Validate DAGs before dispatch. Allow independent work to finish. A failed dependency blocks descendants. Keep coordinator state off worker threads. Fair access introduces scheduling trade-offs and can still suffer under nonfair tryLock.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Build dependency graph, indegree and cycle detection | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Stable topological ordering and rejected cycle |
| H2 | 08:30–09:30 | Implement concurrent DAG scheduler with worker pool; propagate failure and cancel pending tasks | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Completed, failed and blocked nodes from one execution |
| H3 | 09:30–10:30 | Compare fair access and verify the scheduler's failure boundary | 00–08 plan · 08–38 fairness lab · 38–53 scheduler failure and interruption tests · 53–60 capture and break | Fair access trace and evidence that dependent tasks skip after failure |
| H4 | 10:30–11:30 | Cold Java coding I | 00–05 open prompt and blank editor · 05–50 unseen Java coding I · 50–55 score and commit · 55–60 notes | Runnable cold solution, own tests, changed constraint and score |

## Senior interview rounds

- H4 · 45 min · [Cold Java coding I](../SENIOR_ROUNDS.md#dsa-one)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-12). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Ownership, safe publication and the Java Memory Model](../../docs/learning/JVM.md#ownership-and-visibility). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day12ExerciseTest](../../curriculum/src/test/java/org/tradinglab/concurrency/Day12ExerciseTest.java) before editing [TaskGraph.java](../../common/src/main/java/org/tradinglab/concurrency/TaskGraph.java) (`org.tradinglab.concurrency.TaskGraph`).
2. **Contract.** Implement TaskGraph.order, run and fairAccess. Stable lexicographic topological order, bounded independent work, DONE/FAILED/BLOCKED outcomes.
3. **Example.** A fails, B depends on A and is blocked, C runs independently. Unknown parents and cycles reject before starting work.
4. **Hint ladder.** Separate graph validity from an execution outcome. Use a barrier to prove that independent nodes can overlap.
5. **Common trap.** An executor thread waiting synchronously for work on the same bounded pool can deadlock.
6. **Stretch.** Build your own reader/writer grouping discipline with interrupted-waiter cleanup.

```bash
./mvnw -q -Pexercises -Dtest=Day12ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day12ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

For H4 use the linked Senior coding I prompt as the second coding sample. Keep the ordinary H2 graph drill within H2.

**DSA (30 min in H2).** Alien Dictionary ordering with invalid-prefix input.

**Pattern and evidence.** Kahn topological sort. Distinguish valid ambiguous hints from cycles.

1. When is fail-fast local to descendants useful? Follow-up: global cancellation.
2. How do you bound workers? Follow-up: task rejection.
3. How would you test starvation? Follow-up: can a test prove absence?

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Draw dependencies and write the scheduling rule before comparing a reviewer trace for starvation, rejection or interruption.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-12): complete dag scheduler and fairness 4h`.
