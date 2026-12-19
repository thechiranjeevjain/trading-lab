# Day 09 — Thu 24 Dec 2026 — Bank execution and P&L (2h)

[Day 08](../day-08/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 10](../day-10/README.md)

## Objectives and prerequisite recap

Recap quote acceptance, mark price and venue-side reservations from Day 5.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

When the customer buys EUR, the bank gives up EUR and receives USD.

Signed base and quote balances provide marked value in a consistent unit. Realized P&L requires a cost-basis convention such as FIFO; booked cash alone does not provide realized P&L.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Book client trades against bank; inventory changes; mark-to-market and realized P&L convention | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Signed base/cash ledger and cost-basis explanation |
| H2 | 08:00–09:00 | Reconcile positions, hash-map drill and influence story | 00–10 tests · 10–30 DSA · 30–45 write influence/conflict story · 45–55 viva or referral note · 55–60 break | Trade reconciliation plus a private example of influence and disagreement |

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-09). Write down the failure or invariant the reading helped clarify.

Use the [FX maths sheet](../../docs/glossary/FX_MATH.md) to reconcile the two currencies and walk through the hedge example.

**Concept companion.** [Dealer pricing, inventory signs and hedging](../../docs/learning/MARKETS.md#bank-pricing-and-inventory). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day09ExerciseTest](../../curriculum/src/test/java/org/tradinglab/bank/Day09ExerciseTest.java) before editing [PositionBook.java](../../bank/pnl-engine/src/main/java/org/tradinglab/bank/PositionBook.java) (`org.tradinglab.bank.PositionBook`).
2. **Contract.** Implement PositionBook.book and marked. Bound signed exposure, detect conflicting duplicate RFQ IDs, and compute marked value at a positive price with checked arithmetic.
3. **Example.** Client buy 10 at 102 then sell 4 at 100 gives bank base −6, cash 620 and marked value 14 at 101.
4. **Hint ladder.** Make a two-column sign table. Compute proposed state and check limits before mutating either total.
5. **Common trap.** Forgetting quote currency scale makes a correct sign misleading.
6. **Stretch.** Sketch FIFO lot closing and show realized plus unrealized equals total marked P&L.

```bash
./mvnw -q -Pexercises -Dtest=Day09ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day09ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Aggregate repeated position deltas by currency.

**Pattern and evidence.** Hash aggregation with overflow, zero removal and stable display.

1. Why is bank inventory opposite client side? Follow-up: internalization.
2. Compare realized and marked P&L. Follow-up: rounding at lot close.
3. What happens at limit breach? Follow-up: acceptance and booking atomicity.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Trace signed inventory, cash and P&L yourself. Ask the reviewer to challenge one sign convention with an exact counterexample.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-09): complete bank execution and pl 2h`.
