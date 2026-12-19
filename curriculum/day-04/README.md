# Day 04 — Sat 19 Dec 2026 — Order lifecycle (4h)

[Day 03](../day-03/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 05](../day-05/README.md)

## Objectives and prerequisite recap

Use matching and write an order-state table for new, resting, partial, filled and cancelled.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A cancellation removes only the part still waiting on the book.

The ID directory locates a level. The reference scans within that level to retain FIFO on partial reduction. A production design can index linked nodes for faster unlink.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Implement cancellation and order-ID index | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Cancellation state table and index sketch |
| H2 | 08:30–09:30 | Test duplicate ID, partial cancellation, invalid quantities and price ticks | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Duplicate, partial cancel and invalid quantity trace |
| H3 | 09:30–10:30 | Implement synthetic client generator and deterministic event seed; test conservation | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Reproducible seed log and quantity conservation total |
| H4 | 10:30–11:30 | Lifecycle practical and recruiter screen | 00–05 reset · 05–30 match/cancel and interval review · 30–45 recruiter mock · 45–55 record feedback and commit · 55–60 break | Match/cancel trace, recruiter pitch, three evidence claims and round-format questions |

## Senior interview rounds

- H4 · 15 min · [Recruiter and role fit](../SENIOR_ROUNDS.md#recruiter)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-04). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Order book, price-time priority and reservations](../../docs/learning/MARKETS.md#exchange-and-order-book). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day04ExerciseTest](../../curriculum/src/test/java/org/tradinglab/exchange/Day04ExerciseTest.java) before editing [OrderLifecycle.java](../../exchange/order-book/src/main/java/org/tradinglab/exchange/OrderLifecycle.java) (`org.tradinglab.exchange.OrderLifecycle`).
2. **Contract.** Implement submit, cancel and seeded. Cancel at most remaining units, return zero for inactive IDs, preserve priority on reductions, and reject duplicate historical IDs. Seed makes generation reproducible.
3. **Example.** A resting order with 4 units reduced by 2 remains ahead of the next same-price order. Sum resting quantities plus twice each fill equals offered units before cancellations.
4. **Hint ladder.** Identify whether the maker remains after each fill. Separate file-free data generation from engine behavior.
5. **Common trap.** Full cancellation must remove empty levels and the active ID entry.
6. **Stretch.** Prototype a cancellation path that avoids scanning price levels.

```bash
./mvnw -q -Pexercises -Dtest=Day04ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day04ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (30 min in H2).** Minimum meeting rooms from intervals.

**Pattern and evidence.** Sort and min-heap, or sweep. Compare half-open endpoints.

1. When can an ID be reused? Follow-up: process restart.
2. Partial reduction and amend increase? Follow-up: fairness.
3. How would you debug a conservation failure? Follow-up: smallest reproducible seed.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Run the order-lifecycle skill on your own design sketch. Check that the agent stays inside the learner scope and names cancel edge cases.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-04): complete order lifecycle 4h`.
