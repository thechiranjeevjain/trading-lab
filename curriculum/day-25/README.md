# Day 25 — Sat 09 Jan 2027 — FIX transport (4h)

[Day 24](../day-24/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 26](../day-26/README.md)

## Objectives and prerequisite recap

Recap transport sequencing, app action IDs, and POSIX loopback sockets.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

An agreed envelope format and numbered messages help peers spot misses or repeats.

FIX session logon, heartbeat, sequencing and resend are distinct from business order, execution report and client request ID. Use QuickFIX/J for protocol handling; the Java exercise models one downstream gate.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Create local QuickFIX/J initiator/acceptor; learn session sequence, heartbeat, execution report | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Loopback FIX session and Logon trace |
| H2 | 08:30–09:30 | Send synthetic message and process response; test duplicate/expired client action | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | NewOrderSingle to ExecutionReport and duplicate ID outcome |
| H3 | 09:30–10:30 | Implement OUCH enter and cancel over local TCP; exercise order retries and the risk limit | 00–08 plan · 08–50 implement and test · 50–55 measure/verify · 55–60 break | Loopback OUCH repeat and conflict evidence plus reservation balance |
| H4 | 10:30–11:30 | E-trading protocol round and checkpoint on transports | 00–05 open scenario · 05–30 FIX/late RFQ recovery round · 30–45 FIX vs Kafka vs TCP viva · 45–55 checkpoint grade and commit · 55–60 break | Session and trade reconciliation trace, venue risk escalation and checkpoint grade |

## Senior interview rounds

- H4 · 25 min · [E-trading protocol and recovery](../SENIOR_ROUNDS.md#trading-connectivity)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/INTEGRATIONS.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-25). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Framing, sequence, offsets and effects](../../docs/learning/MESSAGING.md#bytes-messages-and-effects). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day25ExerciseTest](../../curriculum/src/test/java/org/tradinglab/connectivity/Day25ExerciseTest.java) before editing [SessionGate.java](../../connectivity/fix-gateway/src/main/java/org/tradinglab/connectivity/SessionGate.java) (`org.tradinglab.connectivity.SessionGate`).
2. **Contract.** Implement SessionGate.receive. Gap does not advance transport sequence. Accept or reject in-order business messages while advancing transport; keep independent accepted ID tracking.
3. **Example.** Seq 2 before 1 is GAP. Seq 1 action a is accepted; seq 2 action a is duplicate business intent.
4. **Hint ladder.** Draw transport state and business state side by side. Use loopback only.
5. **Common trap.** Treat FIX as merely a message encoding and you'll miss reconnect and resend semantics.
6. **Stretch.** Add loopback TCP/UDP byte timing with equal payload and no network comparison claims.

```bash
./mvnw -q -Pexercises -Dtest=Day25ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day25ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the loopback QuickFIX/J recipe and capture Logon, NewOrderSingle and ExecutionReport. Repeat the same client action ID.

## Scheduled OUCH order entry

Use H3 for this loopback socket exercise. H1 and H2 cover FIX, and H4 contains the timed recovery round. Compare how FIX session sequencing and the synthetic OUCH account reference identify different things.

This lab's loopback path admits orders independently of a feed. Day 28 uses the same order state machine with the [ITCH freshness gate](../day-28/README.md#scheduled-aeron-gap-and-order-retry).

1. Read [the tests](../src/test/java/org/tradinglab/connectivity/OuchOrderEntryExerciseTest.java) and [the protocol scope](../../docs/runbooks/NATIVE_CONNECTIVITY.md#ouch-order-entry).
2. Complete `enter` and `cancel` in [OuchOrderEntry.java](../../connectivity/fix-gateway/src/main/java/org/tradinglab/connectivity/OuchOrderEntry.java). Work through the stored decision, allowed reference order, limit check and state mutation in that order. A $400 reservation against a $1,000 fixture limit leaves $600 capacity. Prices in code use integer ticks.
3. Run the loopback test. For the log, capture the accepted retry, conflict and full cancellation, and show that the retry after cancel leaves the open count at zero.

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=OuchOrderEntryExerciseTest test
```

## DSA and viva

**DSA (30 min in H2).** Clone an undirected graph with cycles.

**Pattern and evidence.** BFS or DFS with old-to-new node map.

1. What should resend recover? Follow-up: PossDupFlag.
2. FIX vs Kafka? Follow-up: counterparty session versus fanout.
3. Does a heartbeat prove app readiness? Follow-up: stalled matching owner.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Trace FIX sequencing unaided. Ask the reviewer for one resend or gap example and check it against the wire data.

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

Suggested commit message `lab(day-25): complete fix transport 4h`.
