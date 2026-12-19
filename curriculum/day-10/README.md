# Day 10 — Fri 25 Dec 2026 — Hedging and routing (2h)

[Day 09](../day-09/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 11](../day-11/README.md)

## Objectives and prerequisite recap

Connect Day 6–9 components to a Day 3 venue. Spot is the core instrument.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A bank that is short buys from a simulated venue to reduce the short.

Choose best eligible price, deterministic tie break and available size. Hedge fills reconcile residual inventory. A forward fixes a later value date and a swap pairs two opposite legs of different dates.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Route simulated hedge order to venue; select eligible liquidity and limit inventory | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Route decision table with both signs and no eligible liquidity |
| H2 | 08:00–09:00 | Demo end-to-end client RFQ → bank fill → hedge via venue; test failures; review spot vs forwards; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | RFQ-to-hedge trace and residual inventory after simulated fill |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-10). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Dealer pricing, inventory signs and hedging](../../docs/learning/MARKETS.md#bank-pricing-and-inventory). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day10ExerciseTest](../../curriculum/src/test/java/org/tradinglab/bank/Day10ExerciseTest.java) before editing [HedgeRouter.java](../../bank/hedging-engine/src/main/java/org/tradinglab/bank/HedgeRouter.java) (`org.tradinglab.bank.HedgeRouter`).
2. **Contract.** Implement HedgeRouter.route. If outside the band choose a fresh, valid venue, cap size and route against bank inventory. No eligible venue returns empty.
3. **Example.** Inventory −20 with target band 2 and best ask size 4 sends one BUY for 4, leaving −16 if filled.
4. **Hint ladder.** Compute the required sign before sorting. Make deterministic ties explicit.
5. **Common trap.** Route creation does not prove a fill. Do not book a hedge success from a route receipt alone.
6. **Stretch.** Simulate opposing client flow arriving before a hedge and compute the residual.

```bash
./mvnw -q -Pexercises -Dtest=Day10ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day10ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Minimum jumps to reach final index.

**Pattern and evidence.** Greedy frontier. Explain the unreachable case.

1. How should a rejected hedge affect risk? Follow-up: quote throttling.
2. Why tie-break venue IDs? Follow-up: reproducible replay.
3. How do forward points change a quote? Follow-up: what is omitted by spot?

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** After writing the hedge invariant, delegate a small test fixture or adapter task and inspect its effect on net inventory.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-10): complete hedging and routing 2h`.
