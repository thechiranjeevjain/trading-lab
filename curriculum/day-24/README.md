# Day 24 — Fri 08 Jan 2027 — Spring Boot boundary (2h)

[Day 23](../day-23/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 25](../day-25/README.md)

## Objectives and prerequisite recap

Trace Maven artifact wiring, an in-JVM risk check, and an event sent to another process. Bring the owner-thread and admission concepts from Day 13.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

The receptionist takes a request and hands it to the person authorized to change the ledger.

HTTP retry keys bind payloads to prior replies. A boundary lock is a teaching choice with a serialization cost. For crash-safe idempotency, record request receipts with the durable state transition.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Assemble a Maven runnable JAR and trace an order to a separate consumer | 00–10 reading · 10–20 draw build and process boundaries · 20–50 wire, package, and trace · 50–55 capture · 55–60 break | BOM and runtime dependency, runnable JAR, and one order ID across two PIDs |
| H2 | 08:00–09:00 | Low-level design, backward-compatible API change and review | 00–05 API baseline checks · 05–50 compatibility design/code/review mock · 50–55 evidence and commit · 55–60 break | Contract, tested compatibility diff, code review comments and rollback trigger |

## Senior interview rounds

- H2 · 45 min · [Low-level design, API change and code review](../SENIOR_ROUNDS.md#lld-api-review)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with the [Maven lab module map](../../connectivity/messaging/maven-lab/README.md). Use the official [Maven dependency mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html) to distinguish version management from dependency inclusion. For the Spring option, use the [adapter notes](../../docs/runbooks/INTEGRATIONS.md) and [Day 24 reading](../../docs/READINGS.md#day-24).

**Concept companion.** [Inline risk and cross-process delivery](../../docs/learning/MESSAGING.md#synchronous-admission-and-asynchronous-delivery). Use it inside the existing reading or viva block.

## Assignment and acceptance

**H1 Maven track.** Follow the [Maven wiring exercise](../../connectivity/messaging/maven-lab/README.md#practice-within-h1). Complete the BOM entry, declare the runtime dependency, and wire the sync risk gate to the async publisher. Keep the Failsafe trace proving the two process IDs and the rejected order's lack of a publish. The H2 API compatibility round uses its own fixture with either H1 track.

**H1 Spring track.** Use this option in the same block if your priority is the HTTP boundary.

1. Read [Day24ExerciseTest](../../curriculum/src/test/java/org/tradinglab/application/Day24ExerciseTest.java) before editing [OrderEndpoint.java](../../exchange/order-book/src/main/java/org/tradinglab/application/OrderEndpoint.java) (`org.tradinglab.application.OrderEndpoint`).
2. **Contract.** Implement OrderEndpoint.submit and exercise the optional Spring boundary. Invalid returns 400, accepted returns 202, exact retry returns its receipt, same key with changed body returns 409.
3. **Example.** POST k/o succeeds; POST k/o again returns identical result. POST k with changed quantity conflicts.
4. **Hint ladder.** List response statuses and whether the handler should be called. Identify what happens after an exception.
5. **Common trap.** Concurrent map get plus put permits two independent handler effects.
6. **Stretch.** Add an HTTP integration test for concurrent identical requests and timeout after commit.

```bash
./mvnw -q -Pexercises -Dtest=Day24ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day24ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the Spring health recipe and exercise HTTP invalid payload, duplicate and conflict cases.

## DSA and viva

H2 is reserved for the API change round. Use the DSA drill below only as a substitution in a later review slot.

**DSA (20 min in H2).** Group anagrams by canonical signature.

**Pattern and evidence.** Hash signature. Compare Unicode assumptions and complexity.

1. Why 202? Follow-up: when use 201 or 409?
2. What does importing a BOM configure? Follow-up: finding the risk provider at runtime.
3. Which thread and process handle each order step? Follow-up: the synchronous gate rejects the order.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Ask QE for an API boundary contract after naming sync and async paths yourself. Validate schema, timeout and one request edge case.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-24): complete spring boot boundary 2h`.
