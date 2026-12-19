# Day 06 — Mon 21 Dec 2026 — FX market data (2h)

[Day 05](../day-05/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 07](../day-07/README.md)

## Objectives and prerequisite recap

Recap units and introduce source timestamps and per-venue sequence separately.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Ignore a late scoreboard if a newer update already arrived.

A consolidated bid can come from one venue and ask from another. Consolidation under stale or crossed inputs should fail closed.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Build venue tick adapter with bid/ask/sequence and staleness | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Venue timestamp/sequence fixture and stale boundary trace |
| H2 | 20:45–21:45 | Validate stale/crossed data, sliding-window DSA and ownership story | 00–10 tests · 10–30 DSA · 30–45 write ownership story · 45–55 viva and commit · 55–60 break | Quote tests and one private ownership story with an observed outcome |

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-06). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Dealer pricing, inventory signs and hedging](../../docs/learning/MARKETS.md#bank-pricing-and-inventory). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day06ExerciseTest](../../curriculum/src/test/java/org/tradinglab/bank/Day06ExerciseTest.java) before editing [VenueFeed.java](../../bank/market-data/src/main/java/org/tradinglab/bank/VenueFeed.java) (`org.tradinglab.bank.VenueFeed`).
2. **Contract.** Implement ingest and aggregate. Ignore duplicate or regressing updates, future timestamps and prices outside maxAge. Return empty for no eligible or a crossed aggregate.
3. **Example.** A 99/105 and B 102/104 at compatible times consolidate to 102/104.
4. **Hint ladder.** Draw separate eligibility and ranking gates. Check both age boundary and future timestamp.
5. **Common trap.** Receiving time and source time encode different failure modes.
6. **Stretch.** Include venue/source provenance on each best side.

```bash
./mvnw -q -Pexercises -Dtest=Day06ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day06ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Find maximum in each size-k sliding window.

**Pattern and evidence.** Monotonic deque. Check all-equal and k=1.

1. Can consolidated data cross despite valid individual books? Follow-up: latency skew.
2. How do you handle reset sequence? Follow-up: reconnect epoch.
3. What is the staleness boundary? Follow-up: clock jumps.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use the existing H2 DSA block for the prompt and review.

<details>
<summary>Review after your attempt</summary>

- [Sliding Window Maximum](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/day3/session1/SlidingWindowMaximum.java#L463)

</details>

## AI engineering practice

**H1 · Learning mode.** Turn one FX tick input into typed requirements. Compare an unstructured prompt with one that names tick units and rejects bad snapshots.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-06): complete fx market data 2h`.
