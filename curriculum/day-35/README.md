# Day 35 — Tue 19 Jan 2027 — Compose (2h)

[Day 34](../day-34/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 36](../day-36/README.md)

## Objectives and prerequisite recap

Bring a working Docker image and inspect profiles before starting anything.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Profiles let you start just the services needed for one lab.

A profile provides opt-in dependency sets. Resource budgets and named data volumes are explicit. The safe default local deployment is an educational readiness/metrics app rather than a venue.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Add opt-in Compose profiles for app, Kafka, DB, mocks/metrics; constrain memory | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Rendered Compose config and profile memory totals |
| H2 | 20:45–21:45 | Demonstrate complete local vertical slice; validate persistent state, logs, cleanup; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Named volume survives restart or recorded daemon limitation |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/PLATFORM.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-35). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Packaging, process readiness and release evidence](../../docs/learning/PLATFORM.md#from-laptop-to-ready-service). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day35ExerciseTest](../../curriculum/src/test/java/org/tradinglab/platform/Day35ExerciseTest.java) before editing [ProfileBudget.java](../../infrastructure/docker/src/main/java/org/tradinglab/platform/ProfileBudget.java) (`org.tradinglab.platform.ProfileBudget`).
2. **Contract.** Implement ProfileBudget.totalMib, run Compose config then start one mode. Observe logs, loopback ports and persistent state.
3. **Example.** 256 MiB plus 768 MiB totals 1024 MiB; reject a 1000 MiB allowance.
4. **Hint ladder.** Start with enabled services before summing constraints. Inspect profile activation for dependencies.
5. **Common trap.** Exposing ports without an explicit host interface can make local services reachable off-machine.
6. **Stretch.** Bring optional PostgreSQL online alone and inspect its volumes and connectivity.

```bash
./mvnw -q -Pexercises -Dtest=Day35ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day35ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run Compose config, start a single profile, inspect named state and prove it survives a service restart.

## DSA and viva

**DSA (20 min in H2).** Top k frequent config values.

**Pattern and evidence.** Hash frequencies plus heap or buckets.

1. Why profiles? Follow-up: service dependencies.
2. What persists after down? Follow-up: volumes and data loss.
3. Kafka on laptop concerns? Follow-up: throttling and JVM overhead.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Ask for a Compose startup diagnosis from readiness, logs and port state. Run one independently chosen check before accepting the advice.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-35): complete compose 2h`.
