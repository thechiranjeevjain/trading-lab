# Day 05 — Sun 20 Dec 2026 — Pre-trade risk (4h)

[Day 04](../day-04/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 06](../day-06/README.md)

## Objectives and prerequisite recap

Recap Day 3 fills and cancel release. Treat credit and inventory as venue-entry limits in this day.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Set aside spending money before saying yes, then use it or give it back.

Reserve bid cash at the worst acceptable price and ask inventory at offered units. Reconcile fills at actual price. The lab ledger is single-owner and scans open reservations.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Model available balances, credit/position limits, reservations/release | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Per-client reservation ledger for one buy and one sell |
| H2 | 08:30–09:30 | Validate before database-free hot path; test rejected orders and fill reconciliation | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Rejection and price-improvement reconciliation |
| H3 | 09:30–10:30 | Create simulator scenario with multiple clients; reconcile balance/positions | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Two-client conservation and balance totals |
| H4 | 10:30–11:30 | Closed-book checkpoint 1: order book plus risk; topological-sort primer; record gaps | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Checkpoint score and one evidence-backed miss |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-05). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Order book, price-time priority and reservations](../../docs/learning/MARKETS.md#exchange-and-order-book). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day05ExerciseTest](../../curriculum/src/test/java/org/tradinglab/exchange/Day05ExerciseTest.java) before editing [ReservationLedger.java](../../exchange/risk-engine/src/main/java/org/tradinglab/exchange/ReservationLedger.java) (`org.tradinglab.exchange.ReservationLedger`).
2. **Contract.** Implement register, reserve, fill, release and balance. Reject overcommit and invalid fills without partial accounting; reconcile two clients separately.
3. **Example.** Reserve 1000 for a 10-unit buy at 100. Execute 3 at 90; cash is 730, resting reserve 700 and free cash 30.
4. **Hint ladder.** Draw settled versus reserved balances. Compute the entire next account before publishing it.
5. **Common trap.** Checking the balance before placing two concurrent reservations introduces a race.
6. **Stretch.** Connect rejection and cancel release to one deterministic venue command loop.

```bash
./mvnw -q -Pexercises -Dtest=Day05ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day05ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (30 min in H2).** Course Schedule I with an added cycle.

**Pattern and evidence.** Directed graph and indegree. Give a cycle example and result.

1. Why reserve at limit? Follow-up: price improvement.
2. Who owns balance and reservation? Follow-up: multiple symbols.
3. What if the second leg fails? Follow-up: atomic settlement boundary.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Review Exercise 83's rejection and ownership rules in the existing H4 checkpoint reflection. Use the Course Schedule reference after the H2 attempt.

- [83 · Pre-trade risk check](../../../TechStudyNotes/Concurrency/src/main/java/org/chijai/practice/problems/Exercise83PreTradeRisk.java) · [JUnit 83](../../../TechStudyNotes/Concurrency/src/test/java/org/chijai/practice/problems/Exercise83PreTradeRiskTest.java)

<details>
<summary>Review after your attempt</summary>

- [Course Schedule](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/day8/graph/session2/CourseSchedule.java#L257)
- [83 · Pre-trade risk reference](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/concurrency/Exercise83PreTradeRisk.java)

</details>

## AI engineering practice

**H1 · Learning mode.** Write the pre-trade balance invariant and one breach example unaided. Ask QE to challenge the negative case and show no partial reservation.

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

Suggested commit message `lab(day-05): complete pretrade risk 4h`.
