# Day 03 — Fri 18 Dec 2026 — Matching (2h)

[Day 02](../day-02/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 04](../day-04/README.md)

## Objectives and prerequisite recap

Bring a working Day 2 book and draw one incoming trade across two resting orders.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A buyer accepts sellers at or below their limit. Each matched order gives up only the quantity it fills.

Resting limit sets the execution price. Each fill debits the same quantity from maker and taker and advances the trade sequence. Only an unmatched remainder enters the book.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Implement compatible limit orders and trade generation; partial fill and remaining quantity | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Two-level marketable order trace and partial-fill runner |
| H2 | 08:00–09:00 | Test crossing, non-crossing, FIFO and price rules; heap drill; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | FIFO, same-price and non-crossing test evidence |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-03). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Order book, price-time priority and reservations](../../docs/learning/MARKETS.md#exchange-and-order-book). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day03ExerciseTest](../../curriculum/src/test/java/org/tradinglab/exchange/Day03ExerciseTest.java) before editing [Matching.java](../../exchange/matching-engine/src/main/java/org/tradinglab/exchange/Matching.java) (`org.tradinglab.exchange.Matching`).
2. **Contract.** Implement Matching.submit. Sequence trades in matching order, stop at the first incompatible price, and preserve the priority of a partially filled resting order.
3. **Example.** Sell a=3 and b=3 at 100. Buy 4 at 110 produces a:3 then b:1, both at 100.
4. **Hint ladder.** Trace best-price evolution, then maker transitions for exact, partial and empty fills.
5. **Common trap.** Using the aggressor limit for every print distorts execution reports.
6. **Stretch.** Record an invariant linking all original quantities to execution plus remaining.

```bash
./mvnw -q -Pexercises -Dtest=Day03ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day03ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Merge k sorted order streams by timestamp.

**Pattern and evidence.** Heap with one frontier per stream. Explain O(n log k).

1. Why use maker price? Follow-up: market orders.
2. Which state is single-owner? Follow-up: snapshots.
3. How do you bound cost? Follow-up: a sweep of many levels.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Create a two-file context for matching. Explain which book implementation detail the reviewer actually needs and test a partial-fill trace.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-03): complete matching 2h`.
