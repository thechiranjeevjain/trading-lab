# Day 28 — Tue 12 Jan 2027 — Market data stream (2h)

[Day 27](../day-27/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 29](../day-29/README.md)

## Objectives and prerequisite recap

Recap event keys, committed sequence and snapshot watermark.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A slow reader can take a fresh picture when too many changes have already fallen off the board.

Use a bounded replay window. If the cursor is too old, send a complete snapshot including its sequence so replay can continue without unbounded buffering.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Add minimal client stream endpoint or CLI events; query current book/trades | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Bounded quote-feed snapshot and cursor contract |
| H2 | 20:45–21:45 | Verify stream bounds and practise Java/Spring service fluency | 00–10 slow-subscriber tests · 10–35 Java and Spring failure-boundary round · 35–55 cache DSA and evidence · 55–60 break | Stream results, bounded retry/deadline and transaction decision, cache trace |

## Senior interview rounds

- H2 · 25 min · [Core Java and Spring service fluency](../SENIOR_ROUNDS.md#java-service)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-28). Write down the failure or invariant the reading helped clarify.

## Assignment and acceptance

1. Read [Day28ExerciseTest](../../curriculum/src/test/java/org/tradinglab/connectivity/Day28ExerciseTest.java) before editing [MarketStream.java](../../bank/market-data/src/main/java/org/tradinglab/connectivity/MarketStream.java) (`org.tradinglab.connectivity.MarketStream`).
2. **Contract.** Implement MarketStream publish/poll for ordered contiguous updates, bounded memory and snapshot fallback. Treat Update.quote as the whole quote snapshot for this lab.
3. **Example.** With capacity 2 and seq 1,2,3 retained, after 0 returns snapshot 3, while after 1 returns updates 2,3.
4. **Hint ladder.** Mark the oldest deliverable cursor as first retained sequence minus one.
5. **Common trap.** A snapshot without a watermark can cause missed or duplicate changes during reconnect.
6. **Stretch.** Build a read-only cursor client over localhost and log slow consumer behavior.

```bash
./mvnw -q -Pexercises -Dtest=Day28ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day28ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Implement LFU cache sketch with LRU tie-break.

**Pattern and evidence.** Frequency buckets and minimum frequency tracking.

1. How do you detect a slow subscriber? Follow-up: demand tracking.
2. When can snapshots replace deltas? Follow-up: deletions.
3. How much history can you hold? Follow-up: many instruments.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use Exercise 67 as the thread-safety follow-up during the H2 cache drill. Keep the TradingLab LFU prompt as the first attempt.

- [67 · Concurrent LFU](../../../TechStudyNotes/Concurrency/src/main/java/org/chijai/practice/problems/Exercise67ConcurrentLfuCache.java) · [JUnit 67](../../../TechStudyNotes/Concurrency/src/test/java/org/chijai/practice/problems/Exercise67ConcurrentLfuCacheTest.java)

<details>
<summary>Review after your attempt</summary>

- [67 · Concurrent LFU reference](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/concurrency/Exercise67ConcurrentLfuCache.java)

</details>

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-28): complete market data stream 2h`.
