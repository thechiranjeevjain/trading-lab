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
| H1 | 06:30–07:30 | Recover an ITCH book and use its freshness to gate OUCH entry over Aeron IPC | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Book watermark, retry receipt and reservation before and after recovery |
| H2 | 20:45–21:45 | Verify the Aeron gap-and-retry flow and practise Java/Spring service fluency | 00–10 gap and retry tests · 10–35 Java and Spring failure-boundary round · 35–55 cache DSA and evidence · 55–60 break | ITCH replay and one OUCH reservation, transaction decision, cache trace |

## Senior interview rounds

- H2 · 25 min · [Core Java and Spring service fluency](../SENIOR_ROUNDS.md#java-service)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-28). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Framing, sequence, offsets and effects](../../docs/learning/MESSAGING.md#bytes-messages-and-effects). Use it inside the existing reading or viva block.

## Assignment and acceptance

The scheduled practical starts with [ITCH feed recovery](#scheduled-itch-feed-recovery) and finishes with the [Aeron order retry](#scheduled-aeron-gap-and-order-retry). The bounded client-stream exercise is an alternate use of H1.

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

## Scheduled ITCH feed recovery

Start the H1 practical with inbound feed recovery. Use the end of that practical for the Aeron connection below. The timed Java/Spring round starts at minute 10 of H2.

1. Read [the tests](../src/test/java/org/tradinglab/connectivity/ItchRecoveryExerciseTest.java) and [the recovery trace](../../docs/runbooks/NATIVE_CONNECTIVITY.md#itch-feed-recovery).
2. Implement sequence gating and snapshot installation in [ItchRecovery.java](../../connectivity/messaging/src/main/java/org/tradinglab/connectivity/ItchRecovery.java). Write out `lastApplied`, highest seen, and whether the book is stale for arrivals `1, 3, 2, 3, 3`. The decoder and order mutations are supplied, so this lab can run independently of the benchmark TODO.
3. Save a short trace showing the book held at sequence 1, caught up to 3 and stayed unchanged on a duplicate. Repeat with a snapshot below the observed gap and a snapshot that covers it.

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=ItchRecoveryExerciseTest test
```

## Scheduled Aeron gap and order retry

Use the last 10 minutes of the H1 practical to wire the gate and the first 10 minutes of H2 to run the failure trace. The [Day 25 OUCH exercise](../day-25/README.md#scheduled-ouch-order-entry), [Day 27 Aeron offer exercise](../day-27/README.md#scheduled-aeron-ipc), and ITCH recovery above are prerequisites.

1. Read [the end-to-end test](../src/aeron-test/java/org/tradinglab/connectivity/AeronVenueFlowExerciseTest.java) and mark the two identities in the trace. A new request uses a new wire correlation. A retry carries the original OUCH UserRefNum.
2. Implement the order gate in [AeronVenueFlow.java](../../connectivity/messaging/src/aeron/java/org/tradinglab/connectivity/AeronVenueFlow.java). Check both initialization and freshness, then pass the decision to the OUCH entry point. In [OuchOrderEntry.java](../../connectivity/fix-gateway/src/main/java/org/tradinglab/connectivity/OuchOrderEntry.java), resolve any historical receipt and reference order before rejecting a new Enter for an unavailable book. That transient rejection must leave the reference reusable. Cancels remain available.
3. Run the test. Log the feed watermark at the gap and after replay, the count of unpublished replies, and the reservation after the retry. Explain how closing the reply subscription creates an ambiguous order outcome for the sender.

```powershell
.\mvnw.cmd -q '-Paeron-ipc,exercises' -Dtest=AeronVenueFlowExerciseTest test
```

See the [wire and failure trace](../../docs/runbooks/NATIVE_CONNECTIVITY.md#aeron-feed-to-order-flow). [Day 41](../day-41/README.md#local-aeron-itch-gap-and-ouch-retry) reuses this bridge with matching, risk settlement and a durable receipt.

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

## AI engineering practice

**H1 · Delivery mode.** Have QE generate a small missing-update trace. Inspect the watermark and explain how a consumer detects a gap without trusting logs blindly.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-28): complete market data stream 2h`.
