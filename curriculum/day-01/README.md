# Day 01 — Wed 16 Dec 2026 — Environment & baseline (2h)

[Baseline diagnostic](../ASSESSMENTS.md#baseline-diagnostic) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 02](../day-02/README.md)

## Objectives and prerequisite recap

Start with Java 21, Maven Wrapper and Git. Run the diagnostic cold and compare Windows with the intended WSL setup.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

An order asks to buy or sell. A trade records an actual fill between two distinct order IDs.

EUR/USD uses USD per EUR. One price tick is USD 0.00001 per EUR and quantity is whole EUR. An integer price times quantity is exposure in USD tick-units. In the lab, arithmetic overflow rejects input.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Check WSL, Java 21, Maven/Git; create learner scaffold; run smoke test | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Java 21 wrapper version and successful baseline smoke output |
| H2 | 08:00–09:00 | Read trading glossary, model Order/Trade and unit conventions; arrays/hashmap exercise; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Order/Trade invariant sheet, first failing/passing test transcript and Two Sum edge cases |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/SETUP.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-01). Write down the failure or invariant the reading helped clarify.

Before the H2 model exercise, review the [price-scale and notional example](../../docs/glossary/FX_MATH.md).

**Concept companion.** [Order book, price-time priority and reservations](../../docs/learning/MARKETS.md#exchange-and-order-book). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day01ExerciseTest](../../curriculum/src/test/java/org/tradinglab/common/Day01ExerciseTest.java) before editing [Market.java](../../common/src/main/java/org/tradinglab/common/Market.java) (`org.tradinglab.common.Market`).
2. **Contract.** Implement Market.validate, validateTrade and quoteTickUnits. Reject blank IDs, invalid symbol format, missing side, zero or negative values, nonpositive trade sequence and identical maker/taker IDs. Check notional on construction.
3. **Example.** 110025 ticks and 100 units yield 11002500 USD tick-units, or USD 110.02500. Long.MAX_VALUE times 2 must raise ArithmeticException.
4. **Hint ladder.** First annotate units on paper. Next list constructor invariants. Only then choose how Java surfaces arithmetic overflow.
5. **Common trap.** A client BUY is in the base currency. A marketable order remains an order until a fill is produced.
6. **Stretch.** Design a display conversion with an explicit rounding boundary.

```bash
./mvnw -q -Pexercises -Dtest=Day01ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day01ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the baseline smoke first. Keep your Day 1 change in Market.java and leave the reference closed.

## DSA and viva

**DSA (20 min in H2).** Two Sum. Return any two distinct indices that add to a target.

Use the [exact Day 01 question and test cases](../DSA.md#day-01--two-sum).

**Pattern and evidence.** Hash lookup. Test duplicates, no answer and numeric width, then compare brute force complexity.

1. Why use ticks? Follow-up: what would change for JPY pairs?
2. Where should overflow be rejected? Follow-up: discuss intermediate calculations.
3. What distinguishes an order, trade, and acknowledgement? Follow-up: what can time out after success?

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use the existing H2 DSA block. Keep TradingLab's empty-result and full integer-range requirements when comparing your attempt with the older version.

<details>
<summary>Review after your attempt</summary>

- [Two Sum for an unsorted array](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/day1/Arrays/session2/Three3Sum2Sum.java#L366)

</details>

## AI engineering practice

**H1 · Learning mode.** Write the Order/Trade invariants yourself. Give the architect only the learner path and acceptance command, then compare its risk list before coding unaided.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-01): complete environment  baseline 2h`.
