# Day 26 — Sun 10 Jan 2027 — Kafka and read model (4h)

[Day 25](../day-25/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 27](../day-27/README.md)

## Objectives and prerequisite recap

Use a stable committed-event identifier and one topic/partition for baseline.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Readers keep a bookmark, but a crash can cause them to read a page twice.

At-least-once consumers replay records. Partition offsets describe position and event IDs dedup business effects. Atomic persistence of projection and dedup controls crash outcomes.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Run a single broker and prepare the disposable SQL lab | 00–10 reading and prerequisites · 10–37 broker/topic/event contract · 37–52 prepare SQL lab · 52–60 record availability and break | Topic/partition design, event envelope and local PostgreSQL availability |
| H2 | 08:30–09:30 | Publish committed events, consume with dedup and offsets | 00–23 one-broker projection · 23–53 ordered-window DSA · 53–60 evidence and break | Four offsets, deduplicated position and DSA trace |
| H3 | 09:30–10:30 | PostgreSQL, transaction and messaging round | 00–05 open SQL lab · 05–55 SQL query/plan/dedup/crash round · 55–60 score and save evidence | Query and plans, duplicate transaction outcome, and commit/offset timeline |
| H4 | 10:30–11:30 | Pause/restart the consumer, inspect retries and defend the outbox boundary | 00–05 reset · 05–27 pause/restart and observe lag · 27–45 projection tests and crash replay · 45–55 viva and commit · 55–60 break | Restart lag, projection result, and a reasoned at-least-once/outbox answer |

## Senior interview rounds

- H3 · 50 min · [PostgreSQL and messaging correctness](../SENIOR_ROUNDS.md#sql-messaging)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/INTEGRATIONS.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-26). Write down the failure or invariant the reading helped clarify.

## Assignment and acceptance

1. Read [Day26ExerciseTest](../../curriculum/src/test/java/org/tradinglab/connectivity/Day26ExerciseTest.java) before editing [TradeProjection.java](../../connectivity/messaging/src/main/java/org/tradinglab/connectivity/TradeProjection.java) (`org.tradinglab.connectivity.TradeProjection`).
2. **Contract.** Implement TradeProjection.apply, position and nextOffset. Verify duplicate IDs and offsets, reject gaps and conflicting payload, and advance offsets on valid duplicate business events.
3. **Example.** Event e1 at offset 0 applies once. Event e1 at offset 1 updates offset only.
4. **Hint ladder.** Define offset and publication ordering in a single transaction before adding PostgreSQL.
5. **Common trap.** Committing the offset before applying the effect can lose it on crash.
6. **Stretch.** Add a unique event key and read model update in the same database transaction.

```bash
./mvnw -q -Pexercises -Dtest=Day26ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day26ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the one-broker local recipe, use offsets and event IDs independently, then compare lag before and after restarting a consumer.

## DSA and viva

**DSA (30 min in H2).** Longest subarray with bounded max-minus-min.

**Pattern and evidence.** Monotonic deques with two pointers.

1. When might a Kafka consumer see a duplicate? Follow-up: crash timing.
2. What should the partition key represent? Follow-up: ordering and hot symbols.
3. What is an outbox? Follow-up: duplicate publication.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-26): complete kafka and read model 4h`.
