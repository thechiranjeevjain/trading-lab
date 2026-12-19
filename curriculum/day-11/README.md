# Day 11 — Sat 26 Dec 2026 — Concurrency primitives (4h)

[Day 10](../day-10/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 12](../day-12/README.md)

## Objectives and prerequisite recap

Recap invariant ownership and use a size-one queue to force full and empty transitions.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A shelf has limited spots. A producer waits until a spot opens; a consumer waits until a job arrives.

Guard conditions under a lock and recheck after waking. Closing linearizes admission, wakes waiters and drains accepted jobs. Interruptible waits preserve cancellation.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Implement bounded blocking queue with lock/conditions | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Capacity-one queue trace including empty and full paths |
| H2 | 08:30–09:30 | Write contention tests, interrupt handling, while guard and shutdown; solve LeetCode-style producer/consumer | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Wake-up/interrupt result and producer-consumer DSA trace |
| H3 | 09:30–10:30 | Build custom worker pool around queue; define lifecycle/backpressure | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Worker lifecycle sketch and completed/failed task Futures |
| H4 | 10:30–11:30 | Closed-book queue + pool follow-ups on rejection, cancellation, timeout; DSA, checkpoint 2 | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Queue/pool checkpoint score and shutdown explanation |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-11). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Ownership, safe publication and the Java Memory Model](../../docs/learning/JVM.md#ownership-and-visibility). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day11ExerciseTest](../../curriculum/src/test/java/org/tradinglab/concurrency/Day11ExerciseTest.java) before editing [WorkQueue.java](../../common/src/main/java/org/tradinglab/concurrency/WorkQueue.java) (`org.tradinglab.concurrency.WorkQueue`).
2. **Contract.** Implement WorkQueue enqueue, dequeue, shutdown and pool start, schedule and await. Null input is invalid. Close drains; accepted task failures belong to their Future.
3. **Example.** Close a full queue, reject the blocked producer, drain the buffered item and return empty.
4. **Hint ladder.** Separate lock ownership, wake-up mechanism and terminal state. Test using latches and bounded waits.
5. **Common trap.** Using if instead of while around await can corrupt the queue after a competing wake-up.
6. **Stretch.** Compare one condition plus signalAll with separate notEmpty and notFull conditions.

```bash
./mvnw -q -Pexercises -Dtest=Day11ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day11ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (30 min in H2).** Interleave two producer streams while preserving producer order.

**Pattern and evidence.** Queue of frontiers. Validate no duplicates and bounded buffer.

1. What if a producer is interrupted? Follow-up: while closing.
2. What causes a pool deadlock? Follow-up: a task awaits its own child.
3. What does fairness cost? Follow-up: tail latency.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use 09 in the H1 queue lab and 23 in the H3 worker-pool lab to compare contracts or test cases after your own implementation. TradingLab's acceptance suite still determines the lesson result.

- [09 · Bounded Blocking Queue](../../../TechStudyNotes/Concurrency/src/main/java/org/chijai/practice/problems/Exercise09BoundedBlockingQueue.java) · [JUnit 09](../../../TechStudyNotes/Concurrency/src/test/java/org/chijai/practice/problems/Exercise09BoundedBlockingQueueTest.java)
- [23 · Fixed Thread Pool](../../../TechStudyNotes/Concurrency/src/main/java/org/chijai/practice/problems/Exercise23FixedThreadPool.java) · [JUnit 23](../../../TechStudyNotes/Concurrency/src/test/java/org/chijai/practice/problems/Exercise23FixedThreadPoolTest.java)

<details>
<summary>Review after your attempt</summary>

- [09 · Bounded Blocking Queue reference](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/concurrency/BoundedBlockingQueue.java)
- [23 · Fixed Thread Pool reference](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/concurrency/Exercise23FixedThreadPool.java)

</details>

## AI engineering practice

**H1 · Learning mode.** Solve the synchronization exercise unaided. Give the reviewer separate source and test evidence and defend the happens-before edge.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

In the existing H4 checkpoint, use the [test-design prompt](../ASSESSMENTS.md#design-your-own-test) to challenge your first implementation or diagnosis. Keep your own prediction and the evidence from the rerun or trace.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-11): complete concurrency primitives 4h`.
