# Day 15 — Wed 30 Dec 2026 — Partitioning & backpressure (2h)

[Day 14](../day-14/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 16](../day-16/README.md)

## Objectives and prerequisite recap

Use one SingleWriter per symbol. Treat the global allowance as in-flight work priced in units for the lab.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Separate checkout lines keep one customer from blocking every other customer, but the store still shares a stock limit.

Per-partition queues isolate progress. Reserve global allowance atomically, release on rejection, failure, completion or drained cancellation. Long-term inventory checks are a separate state domain.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Partition by instrument; bounded admission, timeout and reject strategy | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Partition/constraint sketch and in-flight reservation model |
| H2 | 08:00–09:00 | Test independent symbols, fairness, shared risk constraints; DSA resource allocator; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Independent instrument sequence and shared budget rejection results |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-15). Write down the failure or invariant the reading helped clarify.

## Assignment and acceptance

1. Read [Day15ExerciseTest](../../src/test/java/org/tradinglab/concurrency/Day15ExerciseTest.java) before editing [Partitions.java](../../src/main/java/org/tradinglab/concurrency/Partitions.java) (`org.tradinglab.concurrency.Partitions`).
2. **Contract.** Implement Partitions.admit. Reject unknown symbols and bad size. Preserve per-symbol ordering and shared budget across concurrent callers.
3. **Example.** A owns 2 of 3 units. B may reserve 1, and a concurrent B request for 2 rejects.
4. **Hint ladder.** Write where reserve/release occur for each exit path. Distinguish cancellation before queue removal from interruption of executing user work.
5. **Common trap.** Releasing twice on cancellation and completion makes the allowance inaccurate.
6. **Stretch.** Add enqueue deadline design and describe starvation by symbol or client.

```bash
./mvnw -q -Pexercises -Dtest=Day15ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day15ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Parking or meeting-room allocation with end times.

**Pattern and evidence.** Min-heap and resource lifecycle. Explain simultaneous arrivals.

1. Partition by symbol or customer? Follow-up: shared inventory.
2. Does partitioning improve tail? Follow-up: skew.
3. When do you release capacity? Follow-up: caller cancellation.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-15): complete partitioning  backpressure 2h`.
