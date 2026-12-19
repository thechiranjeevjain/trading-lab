# Day 30 — Thu 14 Jan 2027 — Failover and fencing (2h)

[Day 29](../day-29/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 31](../day-31/README.md)

## Objectives and prerequisite recap

Distinguish leader selection from enforcement at the resource that accepts writes.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A staff member cannot keep opening a locked room after the key has been replaced.

A trusted authority increments epochs. Every mutation checks the epoch atomically with the protected state. Stable request IDs prevent a committed action from executing again after failover.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Design explicit leader epoch/fencing boundary, demonstrate stale-primary command rejection | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Resource-bound epoch check and stale-writer trace |
| H2 | 08:00–09:00 | Test partition and duplicate retry cases without claiming production consensus; DSA graph; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Conflicting retry rejection and partition assumptions |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-30). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Leases, epochs and stale owners](../../docs/learning/FAILOVER.md#election-and-stale-owners). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day30ExerciseTest](../../curriculum/src/test/java/org/tradinglab/resilience/Day30ExerciseTest.java) before editing [Fencing.java](../../resilience/replication/src/main/java/org/tradinglab/resilience/Fencing.java) (`org.tradinglab.resilience.Fencing`).
2. **Contract.** Implement Fencing.promote and apply with stale-token rejection and conflicting retry detection.
3. **Example.** Epoch 1 updates x. Epoch 2 is promoted. A request bearing epoch 1 is rejected. Retry x under epoch 2 returns its receipt.
4. **Hint ladder.** Draw the predicate and state transition under one monitor. Explain an old leader that is paused during promotion.
5. **Common trap.** The token must be checked near the mutation boundary. A coordinator check alone leaves a time-of-check gap.
6. **Stretch.** Model quorum split and equality between old and new resource views.

```bash
./mvnw -q -Pexercises -Dtest=Day30ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day30ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Detect a redundant connection.

**Pattern and evidence.** Union-find. Compare directed cycle detection and path compression.

1. What makes fencing work? Follow-up: authority unavailable.
2. Why does stale must reject even with lease? Follow-up: suspended process.
3. Does this implement consensus? Follow-up: assumed epoch allocator.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** State the fencing invariant first. Ask the reviewer to target a live stale writer, then record the failed append and higher epoch.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-30): complete failover and fencing 2h`.
