# Day 07 — Tue 22 Dec 2026 — Pricing engine (2h)

[Day 06](../day-06/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 08](../day-08/README.md)

## Objectives and prerequisite recap

Use the Day 6 consolidated range. Reuse integer ticks and distinguish bank inventory from client side.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A dealer that already owns too much of something changes both of its prices to encourage selling it.

The input range is the midpoint plus outward-rounded half-spread. Increment each side outward by 1+floor(units/100)+volatilityTicks. A net long lowers both quotes by inventoryUnits/100, truncated toward zero.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement mid, spread, tick rounding, inventory skew; define buy/sell signs | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Worked mid/spread/skew cases and trader sign table |
| H2 | 20:45–21:45 | Test quote widening on size/volatility, skew direction and stale data; DSA ordered set; viva and commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Pricing tests including checked overflow and one ordered-set trace |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-07). Write down the failure or invariant the reading helped clarify.

Use the [FX maths sheet](../../docs/glossary/FX_MATH.md) to check the units of the spread and inventory skew.

**Concept companion.** [Dealer pricing, inventory signs and hedging](../../docs/learning/MARKETS.md#bank-pricing-and-inventory). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day07ExerciseTest](../../curriculum/src/test/java/org/tradinglab/bank/Day07ExerciseTest.java) before editing [Pricing.java](../../bank/pricing-engine/src/main/java/org/tradinglab/bank/Pricing.java) (`org.tradinglab.bank.Pricing`).
2. **Contract.** Implement Pricing.quote with checked arithmetic and reject missing/crossed input or a nonpositive output bid. Keep the signal synthetic.
3. **Example.** Best 100/103 gives 99/104 for 99 units, then 97/102 for a long inventory of 200 units.
4. **Hint ladder.** Track spread and center separately. Check the direction with a verbal bank sale example.
5. **Common trap.** Multiplying client-side signs through inventory skew often flips the intended behavior.
6. **Stretch.** Cap skew or compare signed truncation with explicit symmetric rounding.

```bash
./mvnw -q -Pexercises -Dtest=Day07ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day07ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Maintain first unoccupied integer near requests with a sorted set.

**Pattern and evidence.** Ordered successor and deterministic collisions.

1. Why round outward? Follow-up: half-tick midpoint.
2. Why widen on size? Follow-up: market impact and adverse selection.
3. What is the sign of a short bank position? Follow-up: client buying.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Compute a bid and ask yourself before giving the architect your pricing contract. Compare the proposed tests against spread and skew invariants.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-07): complete pricing engine 2h`.
