# Day 41 — Mon 25 Jan 2027 — Capstone integration (2h)

[Day 40](../day-40/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 42](../day-42/README.md)

## Objectives and prerequisite recap

Bring venue, pricing/RFQ, journal, restore and evidence from earlier days.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Make one small end-to-end path explainable from a price update to a restored position.

Venue fills and OTC client fills are different events. The teaching demo journals bank inventory deltas with force and verifies restore. A live-grade design would also need atomic audit/receipt transactions and independent recovery evidence.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Run compact end-to-end demo: market data → quote → trade → hedge → journal → backup | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | RFQ ID, client price, hedge fill and journal watermark |
| H2 | 20:45–21:45 | Verify restore, then complete a take-home-style handoff | 00–10 restore and byte check · 10–25 capture benchmark and limitations · 25–50 reviewable handoff round or full-stack variant · 50–55 next action and commit · 55–60 break | Byte comparison, measured limits, one reviewable diff and reproducible handoff |

## Senior interview rounds

- H2 · 25 min · [Capstone take-home and handoff](../SENIOR_ROUNDS.md#portfolio-handoff)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-41). Write down the failure or invariant the reading helped clarify.

## Assignment and acceptance

1. Read [Day41ExerciseTest](../../curriculum/src/test/java/org/tradinglab/application/Day41ExerciseTest.java) before editing [Capstone.java](../../bank/execution-engine/src/main/java/org/tradinglab/application/Capstone.java) (`org.tradinglab.application.Capstone`).
2. **Contract.** Implement Capstone.run and run it in an empty owned directory. Require byte-identical WAL restore and a reproducible net bank position.
3. **Example.** A client buy of 10 makes the bank short; a synthetic venue fills the 10-unit hedge. Restored net inventory is zero with two journal events.
4. **Hint ladder.** Prove happy path before adding tampered checksum and late RFQ. Trace each price, ID and unit.
5. **Common trap.** A zero net position alone does not prove both actions were recorded.
6. **Stretch.** Compare one no-liquidity case and demonstrate nonzero residual.

```bash
./mvnw -q -Pexercises -Dtest=Day41ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day41ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Produce one clean trace and one forced failure trace with journal and restored byte checks.

## DSA and viva

H2 uses the reviewable handoff round. The DSA drill below is an optional substitution in a review slot.

**DSA (20 min in H2).** Recover an itinerary from directed tickets.

**Pattern and evidence.** Eulerian traversal, lexical tie breaks and disconnected inputs.

1. Which effects are committed? Follow-up: send after durable outcome.
2. Where can retries double trade? Follow-up: durable receipts.
3. What did recovery prove? Follow-up: what state is omitted?

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-41): complete capstone integration 2h`.
