# Day 16 — Thu 31 Dec 2026 — JVM diagnostics (2h)

[Day 15](../day-15/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 17](../day-17/README.md)

## Objectives and prerequisite recap

Bring a runnable JDK 21 process and confirm it is the PID you own.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A recording helps find out whether the JVM is spending time creating objects or waiting.

Allocation rate and blocked-thread count suggest different hypotheses. Gather JFR and thread stacks before claiming causation. WSL permissions and host scheduling can alter observations.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Run load, JFR and jcmd/jstack; inspect GC, allocation and thread state | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Owned JVM PID, one Flight Recording or thread dump |
| H2 | 08:00–09:00 | Record JFR findings; reproduce allocation pressure; DSA LRU; explain CPU cache/false sharing | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Two timestamped observations, hypothesis and an LRU trace |

## Ten-minute reading

Start with [the lab notes](../../docs/benchmarks/MEASURE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-16). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Queueing, measurement boundaries and tail latency](../../docs/learning/JVM.md#queueing-and-latency). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day16ExerciseTest](../../curriculum/src/test/java/org/tradinglab/benchmarks/Day16ExerciseTest.java) before editing [JvmSample.java](../../benchmarks/src/main/java/org/tradinglab/benchmarks/JvmSample.java) (`org.tradinglab.benchmarks.JvmSample`).
2. **Contract.** Implement JvmSample.observations using 0.1 B/ns and nonzero blocked-thread thresholds. Run the bounded workload in the benchmark runbook and capture sample context.
3. **Example.** 100000000 bytes over 1 second and two blocked threads yields both hypotheses.
4. **Hint ladder.** Write units beside each field. Choose an event and link it to a recorded stack trace.
5. **Common trap.** Treating a sample as proof of the root cause skips competing hypotheses such as queueing upstream.
6. **Stretch.** Capture a before/after object allocation change under the same conditions.

```bash
./mvnw -q -Pexercises -Dtest=Day16ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day16ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run a bounded JVM process and capture a JFR or thread dump as described in the runbook. Check the PID belongs to your lab.

## DSA and viva

**DSA (20 min in H2).** Build an LRU cache with hash map and doubly linked list.

**Pattern and evidence.** O(1) hit/update/eviction with capacity one.

1. What does BLOCKED mean? Follow-up: compare WAITING.
2. What should you sample with JFR? Follow-up: allocation bias.
3. What is false sharing? Follow-up: expected evidence.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use 48 for the H2 LRU drill and 64 as the thread-safety question in the same block's viva. Use the TradingLab I/O contract when testing the daily prompt.

- [48 · Manual LRU](../../../TechStudyNotes/Concurrency/src/main/java/org/chijai/practice/problems/Exercise48ManualLru.java) · [JUnit 48](../../../TechStudyNotes/Concurrency/src/test/java/org/chijai/practice/problems/Exercise48ManualLruTest.java)
- [64 · Concurrent LRU](../../../TechStudyNotes/Concurrency/src/main/java/org/chijai/practice/problems/Exercise64ConcurrentLruCache.java) · [JUnit 64](../../../TechStudyNotes/Concurrency/src/test/java/org/chijai/practice/problems/Exercise64ConcurrentLruCacheTest.java)

<details>
<summary>Review after your attempt</summary>

- [48 · LRU cache implementation](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/day4/LinkedList/session3/LruCache.java#L114)
- [64 · Concurrent LRU reference](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/concurrency/Exercise64ConcurrentLruCache.java)

</details>

## AI engineering practice

**H1 · Learning mode.** Debug a recorded thread or JFR sample yourself first. Compare the agent's hypothesis and record response time and token usage if available.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-16): complete jvm diagnostics 2h`.
