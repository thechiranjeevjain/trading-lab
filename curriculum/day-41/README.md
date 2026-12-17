# Day 41 — Mon 25 Jan 2027 — Capstone integration (2h)

[Day 40](../day-40/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 42](../day-42/README.md)

## Objectives and prerequisite recap

Bring the order book and reservations from Days 2–5, the bounded owner from Day 13, and the journal and retry contracts from Days 18 and 24.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

An order response can disappear after the exchange has committed the fill. The client sends the same command ID and payload after restart to find out what happened.

In this venue lab, one writer owns both the order book and the reservation ledger. It can work on private in-memory state, then force a single command-and-receipt frame before exposing a result. On an uncertain write, stop serving and rebuild from committed frames. The separate bank capstone exercises the RFQ, hedge, and inventory-restore path.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Wire the order gateway through risk, matching, and the durable receipt | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Command ID, fill price, buyer and seller balances, and committed sequence |
| H2 | 20:45–21:45 | Prove crash and retry, then complete the take-home-style handoff | 00–10 crash and replay · 10–25 retry, verify balances and capture evidence · 25–50 reviewable handoff round or full-stack variant · 50–55 next action and commit · 55–60 break | Lost response, identical receipt, one fill and settlement, and reproducible handoff |

## Senior interview rounds

- H2 · 25 min · [Capstone take-home and handoff](../SENIOR_ROUNDS.md#portfolio-handoff)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-41). Write down the failure or invariant the reading helped clarify.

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

During H2 evidence capture, reuse the [Day 26 Kafka lab](../../docs/runbooks/INTEGRATIONS.md#kafka-order-replay-lab) with `-DorderKafkaDay41=true` if you completed the durable inbox track. It republishes the Day 41 receipt twice and replays both offsets through the Day 24 consumer with one durable effect.

**Bank FX variant for the same blocks.** Implement [Capstone.java](../../bank/execution-engine/src/main/java/org/tradinglab/application/Capstone.java) to demonstrate RFQ → booking → hedge → byte-identical restore. Run the `restoresHedgedNetInventoryFromAByteIdenticalJournal` method if this is your chosen track. Run both tracks together with the day suite after both implementations are ready.

```bash
./mvnw -q -Pexercises -Dtest=Day41ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day41ExerciseTest test
```

The learner suite starts red. Use the focused command for your chosen track while you implement it.

## DSA and viva

H2 uses the reviewable handoff round. The DSA drill below is an optional substitution in a review slot.

**DSA (20 min in H2).** Recover an itinerary from directed tickets.

**Pattern and evidence.** Eulerian traversal, lexical tie breaks and disconnected inputs.

1. What is in the committed frame, and when can the gateway answer? Follow-up: force throws after a partial append.
2. Where can retries double trade? Follow-up: the same ID arrives with a different limit price.
3. What did recovery prove? Follow-up: distinguish child-process termination from loss of storage.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-41): complete capstone integration 2h`.
