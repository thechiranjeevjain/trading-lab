# Day 02 — Thu 17 Dec 2026 — Order book (2h)

[Day 01](../day-01/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 03](../day-03/README.md)

## Objectives and prerequisite recap

Use the Day 1 records. Work with one instrument and compare FIFO to price ordering.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Pick the best shelf first, then take the oldest ticket on that shelf.

A price level orders price across levels and insertion within each level. An immutable query snapshot avoids leaking mutable engine ownership.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Implement bid/ask price levels using ordered maps and FIFO; define price-time priority | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Side-specific ordering sketch and sample book |
| H2 | 08:00–09:00 | Test insertion and best prices; comparator/ordered-map DSA; viva on complexity; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Empty book, best prices and tie-level FIFO results |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-02). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Order book, price-time priority and reservations](../../docs/learning/MARKETS.md#exchange-and-order-book). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day02ExerciseTest](../../curriculum/src/test/java/org/tradinglab/exchange/Day02ExerciseTest.java) before editing [PriceLevels.java](../../exchange/order-book/src/main/java/org/tradinglab/exchange/PriceLevels.java) (`org.tradinglab.exchange.PriceLevels`).
2. **Contract.** Implement PriceLevels.add, best, at and the internal helpers. Use descending bids, ascending asks and FIFO arrival. First accepted order sets the symbol, and order IDs stay reserved.
3. **Example.** Two bids at 102 inserted b2 then b3 return [b2,b3] regardless of older bids at 100.
4. **Hint ladder.** Separate level selection from queue admission. Then decide what invalid input may mutate.
5. **Common trap.** A reversed comparator on the wrong side causes silent price-priority errors.
6. **Stretch.** Estimate the cost to return every order at one level.

```bash
./mvnw -q -Pexercises -Dtest=Day02ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day02ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Merge two sorted iterators without materializing either.

**Pattern and evidence.** Comparator invariants. Explain stability on equal keys with a trace.

1. What makes time priority deterministic? Follow-up: same timestamp.
2. Why a tree map? Follow-up: compare bounded tick arrays.
3. Can callers modify the queue? Follow-up: API and allocation cost.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Write the price-time rule from memory. Ask QE for duplicate-price counterexamples and choose one to run against your own book.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-02): complete order book 2h`.
