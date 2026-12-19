# Day 26 — Sun 10 Jan 2027 — Kafka and read model (4h)

[Day 25](../day-25/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 27](../day-27/README.md)

## Objectives and prerequisite recap

Bring the Day 24 producer and consumer boundary. Start with one Kafka topic, one partition, and a stable committed-event ID. Use the Day 24 wire fixture until your Day 41 gateway can produce a journal.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Readers keep a bookmark, but a crash can cause them to read a page twice.

At-least-once consumers replay records. Partition offsets describe position and event IDs dedup business effects. Atomic persistence of projection and dedup controls crash outcomes.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Run a single broker and prepare the disposable SQL lab | 00–10 reading and prerequisites · 10–37 broker/topic/event contract · 37–52 prepare SQL lab · 52–60 record availability and break | Topic/partition design, event envelope and local PostgreSQL availability |
| H2 | 08:30–09:30 | Implement the durable Kafka order inbox and exercise replay | 00–23 order inbox and dedup test · 23–53 ordered-window DSA · 53–60 evidence and break | One durable order effect, a rejected ID conflict, and a DSA trace |
| H3 | 09:30–10:30 | PostgreSQL, transaction and messaging round | 00–05 open SQL lab · 05–55 SQL query/plan/dedup/crash round · 55–60 score and save evidence | Query and plans, duplicate transaction outcome, and commit/offset timeline |
| H4 | 10:30–11:30 | Crash and restart the Kafka consumer and defend the outbox boundary | 00–05 reset · 05–27 replay the Day 24 event on a broker · 27–45 crash, reopen and compare evidence · 45–55 viva and commit · 55–60 break | Broker offsets, duplicate count, durable effect and a reasoned outbox answer |

## Senior interview rounds

- H3 · 50 min · [PostgreSQL and messaging correctness](../SENIOR_ROUNDS.md#sql-messaging)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/INTEGRATIONS.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-26). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Framing, sequence, offsets and effects](../../docs/learning/MESSAGING.md#bytes-messages-and-effects). Use it inside the existing reading or viva block.

## Assignment and acceptance

The [TradeProjection.java](../../connectivity/messaging/src/main/java/org/tradinglab/connectivity/TradeProjection.java) exercise is the in-memory alternative for these same blocks.

1. Read [OrderInboxTest](../../connectivity/messaging/maven-lab/kafka-bridge/src/test/java/org/tradinglab/mavenlab/kafka/OrderInboxTest.java) before editing [OrderInbox.java](../../connectivity/messaging/maven-lab/kafka-bridge/src/main/java/org/tradinglab/mavenlab/kafka/OrderInbox.java). Implement `apply`. Use the named reactor profile in the [order replay lab](../../docs/runbooks/INTEGRATIONS.md#kafka-order-replay-lab).
2. **Contract.** Atomically save each newly accepted event before exposing its effect. On restart, reconstruct the projection and dedup index from the saved entries. A duplicate with the identical ID and units leaves the stored effect unchanged. Reject a conflicting payload for an existing ID.
3. **Example.** Kafka delivers `day41-7` for 5 units at offsets 0 and 1. A fresh read model shows one order and five units. If the process dies immediately after the first durable apply, replay from offset 0 sees two duplicates against the recovered read model.
4. **Hint ladder.** Identify the stable business key. Decide when a newly applied event becomes observable. Then reason about an exception before the durable file replacement.
5. **Common trap.** Using the Kafka offset as a business identity treats two sends of one order as two effects.
6. **Stretch.** Use a durable cursor with the read model in one transaction. The SQL round in H3 exercises the corresponding transaction boundary.

Run the learner inbox and broker checks in the [order replay lab](../../docs/runbooks/INTEGRATIONS.md#kafka-order-replay-lab). The Day 26 broker check uses a synthetic Day 24 event. On Day 41, turn on the second test to publish an actual committed gateway-engine receipt using the same wire contract.

**In-memory alternative.** Read [Day26ExerciseTest](../../curriculum/src/test/java/org/tradinglab/connectivity/Day26ExerciseTest.java) and focus on offset gaps and duplicate IDs.

```bash
./mvnw -q -Pexercises -Dtest=Day26ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day26ExerciseTest test
```

Both learner exercises start red. Capture the failure for your chosen path and rerun after your implementation.

## DSA and viva

**DSA (30 min in H2).** Longest subarray with bounded max-minus-min.

**Pattern and evidence.** Monotonic deques with two pointers.

1. When might a Kafka consumer see a duplicate? Follow-up: crash timing.
2. What should the partition key represent? Follow-up: ordering and hot symbols.
3. What is an outbox? Follow-up: duplicate publication.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Delegate a duplicate-delivery fixture with stable IDs. Run the live or deterministic replay and review one effect and immutable evidence.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-26): complete kafka and read model 4h`.
