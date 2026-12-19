# Day 41 — Mon 25 Jan 2027 — Capstone integration (2h)

[Day 40](../day-40/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 42](../day-42/README.md)

## Objectives and prerequisite recap

Bring the order book and reservations from Days 2–5, the bounded owner from Day 13, the journal and retry contracts from Days 18 and 24, and the durable Kafka inbox from Day 26.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

An order response can disappear after the exchange has committed the fill. The client sends the same command ID and payload after restart to find out what happened.

In this venue lab, one writer owns both the order book and the reservation ledger. It can work on private in-memory state, then force a single command-and-receipt frame before exposing a result. On an uncertain write, stop serving and rebuild from committed frames. The separate bank capstone exercises the RFQ, hedge, and inventory-restore path.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Wire risk, matching and the durable receipt, then attach the elected order owner to Aeron | 00–10 reading · 10–20 invariants · 20–35 order flow · 35–50 election and Aeron wiring · 50–55 capture · 55–60 break | Durable order identity, feed readiness and the lease-to-epoch trace |
| H2 | 20:45–21:45 | Trace ITCH recovery, primary crash, OUCH retry and Kafka replay, then complete the handoff | 00–10 feed gap and takeover · 10–15 OUCH retry · 15–25 Kafka replay · 25–50 reviewable handoff round or full-stack variant · 50–55 next action and commit · 55–60 break | Higher epoch, original receipt, one fill and settlement, and one Day 24 effect across two Kafka offsets |

## Senior interview rounds

- H2 · 25 min · [Capstone take-home and handoff](../SENIOR_ROUNDS.md#portfolio-handoff)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-41). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [The order trace from commit to one consumer effect](../../docs/learning/CAPSTONE.md#one-order-across-process-death-and-kafka-replay). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day41ExerciseTest](../src/test/java/org/tradinglab/application/Day41ExerciseTest.java). Implement `commit` and `recover` in [DurableOrderFlow.java](../../exchange/matching-engine/src/main/java/org/tradinglab/exchange/DurableOrderFlow.java). The [loopback gateway](../../connectivity/messaging/src/main/java/org/tradinglab/connectivity/DurableOrderGateway.java) and [frame I/O](../../exchange/matching-engine/src/main/java/org/tradinglab/exchange/OrderCommitLog.java) are provided.
2. **Contract.** Accept full-fill buys against the seeded EUR/USD ask. Reserve at the client's limit and settle buyer and seller once at the resting price. Give a new accepted command the next contiguous committed sequence. The same ID and payload return the original receipt. The same ID with a changed payload is a conflict. Rebuild state from the seed and committed receipts before the gateway accepts traffic. Reject an invalid or unaffordable command with no committed record.
3. **Example.** `ORDER 7 110010 5` returns `RECEIPT 1 7 110004 5`. After losing that response, retry it. The buyer still has 5 EUR and 1,449,980 cash tick units. The seller has 15 EUR and 550,020 cash tick units. The committed sequence and fill count both remain 1.
4. **Hint ladder.** Trace risk and one match first. Identify the last operation allowed to fail before a receipt is visible. Then ask what you need from the journal to recognize a retry immediately after restart. Reuse `Matching`, `PriceLevels`, and `ReservationLedger`.
5. **Common trap.** A process-local receipt map works until restart. A fresh map rebuilt from committed records must recognize the old ID before checking today's liquidity or reserving again.
6. **Stretch.** Explain which additional guarantees would be needed for a partially filled order, a replicated acknowledgement, or loss of the storage device.

Run the order-flow track from the repository root.

```bash
./mvnw -q -Pexercises '-Dtest=Day41ExerciseTest#orderFlow*' test
```

```powershell
.\mvnw.cmd -q -Pexercises '-Dtest=Day41ExerciseTest#orderFlow*' test
```

The crash test creates its own directory and loopback listener. It waits for the post-commit marker, forcibly stops its child JVM before the reply, restarts the gateway, and retries. Capture the receipt, fill count, both balances, and whether the journal bytes changed. Record the actual failure if any check fails.

Choose the [combined Aeron, etcd and Kafka track](#aeron-and-kafka-after-primary-failure) after its prerequisites. The [file-backed Aeron track](#local-aeron-itch-gap-and-ouch-retry) and the [etcd and Kafka track](#primarystandby-with-etcd) are alternatives within the same blocks.

**Bank FX variant for the same blocks.** Implement [Capstone.java](../../bank/execution-engine/src/main/java/org/tradinglab/application/Capstone.java) to demonstrate RFQ → booking → hedge → byte-identical restore. Run the `restoresHedgedNetInventoryFromAByteIdenticalJournal` method if this is your chosen track. Run both tracks together with the day suite after both implementations are ready.

```bash
./mvnw -q -Pexercises -Dtest=Day41ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day41ExerciseTest test
```

The learner suite starts red. Use the focused command for your chosen track while you implement it.

## Local Aeron ITCH gap and OUCH retry

Use the [Day 28 Aeron bridge](../day-28/README.md#scheduled-aeron-gap-and-order-retry) and the file-backed Day 41 order flow as prerequisites. Use minutes 35–50 of H1 to wire the adapter and minutes 00–25 of H2 to run the failure trace. These are the same blocks as the etcd and Kafka track. H2's handoff round still starts at minute 25.

1. Read [the end-to-end test](../src/aeron-test/java/org/tradinglab/connectivity/AeronDurableOrderFlowExerciseTest.java). Trace the ITCH sequence, the wire correlation and the OUCH UserRefNum through separate roles.
2. Implement the mapping in [AeronDurableOrderEntry.java](../../connectivity/messaging/src/aeron/java/org/tradinglab/connectivity/AeronDurableOrderEntry.java). Send the OUCH reference, price and quantity to the Day 41 order owner, with the feed's current admission decision. Wait within a finite acknowledgement budget. In [DurableOrderFlow.java](../../exchange/matching-engine/src/main/java/org/tradinglab/exchange/DurableOrderFlow.java), resolve committed receipts and conflicting retries first, then apply the feed gate before reserving risk for a new command.
3. Run the test using real local Aeron IPC and a temporary journal. Record the zero-fill state at the first gap, the single receipt after reopening the journal, the buyer and seller balances after retry, and the byte-for-byte journal comparison.

```powershell
.\mvnw.cmd -q '-Paeron-ipc,exercises' -Dtest=AeronDurableOrderFlowExerciseTest test
```

In Bash, use `./mvnw` in place of `.\mvnw.cmd`. See the [wire and replay trace](../../docs/runbooks/NATIVE_CONNECTIVITY.md#day-41-durable-order-flow-over-aeron).

## Primary/standby with etcd

Complete the local order-flow tests first. In clustered mode, a standby waits while the primary renews a five-second lease. If that primary dies, the standby wins a fresh epoch and replays the same committed commands before it opens its TCP port. A separate test revokes the lease of a **live** primary and sends a new order to its old port after takeover. The old process must return `FENCED` while the next sequence is still free.

1. In H1, read the [failover tests](../src/etcd-test/java/org/tradinglab/exchange/Day41FailoverExerciseTest.java) and implement `tryElect` in the [learner journal](../../resilience/replication/src/etcd/java/org/tradinglab/exchange/EtcdOrderJournal.java). Competing candidates must claim the same leader key only when absent and attach the winning key to their lease. Derive the fencing epoch from that key creation, then run just `competingClaimsCannotReplaceTheCurrentEpoch`.
2. In H2, implement `append`. Put the existing order frame under the next sequence in the **same** etcd transaction that checks the leader's epoch and the unused sequence. An unsuccessful transaction must fence the writer. Run the [failover commands](../../docs/runbooks/STORAGE.md#primarystandby-failover-with-etcd).
3. Capture `TAKEOVER` with the receipt and settled balances, then `FENCED` with the old and new epochs. Explain how the test rules out an unrelated sequence collision. Use these traces in the existing 25-minute handoff round.
4. If the earlier order flow uses the full practical block, use the existing H2 evidence slot to trace the failover tests and explain where the lease check must happen. Finish only what fits and record the next step. Use the file-based or bank variants in the same blocks if you are following one of those tracks.

**Hint ladder.** Draw the lease key and the separate order keys. Ask what creation revision an old writer still holds after the key is recreated. Finally, show where a pause between a leadership read and an unconditional write would admit an old order.

## Replay the etcd journal into the Day 24 consumer

Use the H2 crash and replay block for this track after the Day 26 durable inbox and the Day 41 election and append checks pass. The suite creates its own synthetic order, topics and processes.

1. Open the [learner publisher](../../connectivity/messaging/maven-lab/kafka-bridge/src/etcd/java/org/tradinglab/mavenlab/kafka/EtcdOrderPublisher.java) and implement `publishCommitted`. Use the supplied read-only journal API to replay one committed snapshot and the existing Kafka publisher to send the receipts in sequence. Keep one stable source ID for that journal across publisher restarts.
2. Run [the combined acceptance test](../../docs/runbooks/INTEGRATIONS.md#day-41-etcd-primary-crash-and-kafka-replay). It kills the primary after commit and before its TCP reply, waits for the standby, and publishes the committed order before the client retries. The retry returns the original receipt. A separate publisher sends the same order again and a new consumer process replays both offsets.
3. Record `ETCD_KAFKA_TAKEOVER`, the two `PUBLISHED` offsets for the same ID, the single Day 24 `CONSUME` line and the final `effects=1 units=5`. Use the trace to explain why losing the order acknowledgement and restarting the publisher are distinct cases.

**Hint ladder.** Ask which data survives the missing acknowledgement. Identify the stable fields shared by both publisher invocations. Locate the durable operation in the Day 24 consumer path that makes a replay harmless.

## Aeron and Kafka after primary failure

Use minutes 35–50 of H1 to wire the gateway and minutes 00–25 of H2 to run and explain the trace. This track reuses the earlier [Aeron bridge](../day-28/README.md#scheduled-aeron-gap-and-order-retry), the [Day 41 durable Aeron order flow](#local-aeron-itch-gap-and-ouch-retry), the etcd election and the Day 24 Kafka inbox. The handoff round still starts at H2 minute 25.

1. Read [the acceptance test](../../connectivity/messaging/maven-lab/kafka-bridge/src/aeron-etcd-test/java/org/tradinglab/mavenlab/kafka/AeronEtcdKafkaReplayIT.java). Sketch the ITCH sequence, wire correlation, OUCH business reference, etcd epoch and Kafka event ID. Each identifies a different thing.
2. Complete `wire` in [FencedAeronOrderGateway.java](../../connectivity/messaging/maven-lab/kafka-bridge/src/aeron-etcd/java/org/tradinglab/connectivity/FencedAeronOrderGateway.java). Use the elected order owner after journal replay, give the node its own ITCH book and carry the receipt observer to the Aeron reply boundary.
3. Run the [combined acceptance command](../../docs/runbooks/INTEGRATIONS.md#day-41-aeron-etcd-and-kafka-replay). Capture the blocked Enter before feed recovery, the crash before reply, the higher standby epoch, the original OUCH receipt and the two Kafka offsets. Show one venue settlement and one durable Day 24 consumer effect.

## DSA and viva

H2 uses the reviewable handoff round. The DSA drill below is an optional substitution in a review slot.

**DSA (20 min in H2).** Recover an itinerary from directed tickets.

**Pattern and evidence.** Eulerian traversal, lexical tie breaks and disconnected inputs.

1. What is in the committed frame, and when can the gateway answer? Follow-up: force throws after a partial append.
2. Where can retries double trade? Follow-up: the same ID arrives with a different limit price.
3. What did recovery prove? Follow-up: explain why the storage write must compare the epoch in its own transaction, then explain which operation deduplicates an order published by two separate Kafka producers.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H2 · Delivery mode.** Use the crash and replay evidence for a four-role handoff. Ask an independent reviewer to explain one-fill settlement and apply the gate before approval.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

In the existing H2 handoff, use the [test-design prompt](../ASSESSMENTS.md#design-your-own-test) to challenge your first implementation or diagnosis. Keep your own prediction and the evidence from the rerun or trace.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-41): complete capstone integration 2h`.
