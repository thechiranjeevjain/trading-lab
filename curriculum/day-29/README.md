# Day 29 — Wed 13 Jan 2027 — Replication (2h)

[Day 28](../day-28/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 30](../day-30/README.md)

## Objectives and prerequisite recap

Use durable journals and know what the primary acknowledgement covers.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A second notebook can catch up by copying the pages it missed.

The secondary accepts a contiguous committed prefix and rejects divergence. The teaching primary acknowledges after local force; asynchronous replication may lag and can lose acknowledged events on primary failure.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Replicate sequenced committed events to local secondary process; define ack policy | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Recorded primary and replica watermark before copy |
| H2 | 08:00–09:00 | Restart secondary, replay missing events and compare state; discuss lag and quorum; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Repeated synchronization and equal bytes after local restart |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-29). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Replication lag and quorum](../../docs/learning/FAILOVER.md#replication-and-quorum). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day29ExerciseTest](../../curriculum/src/test/java/org/tradinglab/resilience/Day29ExerciseTest.java) before editing [Replica.java](../../resilience/replication/src/main/java/org/tradinglab/resilience/Replica.java) (`org.tradinglab.resilience.Replica`).
2. **Contract.** Implement Replica.sync. Verify common prefix and all incoming sequence numbers before appending missing confirmed events.
3. **Example.** Existing event 1 plus primary events [1,2] appends only event 2. Retrying gives the same log.
4. **Hint ladder.** Check sequence and contents of shared prefix. Record secondary watermark only after write succeeds.
5. **Common trap.** Replication with no divergence check can overwrite evidence of split brain.
6. **Stretch.** Contrast synchronous replica acknowledgements with the local policy and failure trade-offs.

```bash
./mvnw -q -Pexercises -Dtest=Day29ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day29ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run two file-backed processes through the replica CLI. Record primary and secondary watermarks.

## DSA and viva

**DSA (20 min in H2).** Find the first bad replicated sequence.

**Pattern and evidence.** Binary search on a monotone validation predicate; explain when it is invalid.

1. Why is replication weaker than independent backup for deletion? Follow-up: retention.
2. What is a quorum ack? Follow-up: latency and membership.
3. What happens when replica restarts? Follow-up: truncated tail.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Draw the committed watermark and lag yourself. Compare the proposed diagnosis with one measured replication failure.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-29): complete replication 2h`.
