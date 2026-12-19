# Day 23 — Thu 07 Jan 2027 — Backup scheduler (2h)

[Day 22](../day-22/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 24](../day-24/README.md)

## Objectives and prerequisite recap

Reuse Day 12 scheduler and describe where the backup commits.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Four workers cannot publish the result if the verification worker never succeeded.

Snapshot, copy, verification and publication form a dependency chain. Orchestration records descendants blocked by failure. Staging may be retried using immutable IDs.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Reuse DAG pool to schedule snapshot, parallel copy, verify, publish; fail closed | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Backup DAG and ordered callback log |
| H2 | 08:00–09:00 | Test parent failures/cancellation; compare backup/replication; practice distributed word count HLD; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Failed-copy BLOCKED outcomes and distributed word count sketch |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-23). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Snapshot watermarks, backups and restore evidence](../../docs/learning/DURABILITY.md#snapshots-and-independent-backups). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day23ExerciseTest](../../curriculum/src/test/java/org/tradinglab/storage/Day23ExerciseTest.java) before editing [BackupWorkflow.java](../../resilience/backup/src/main/java/org/tradinglab/storage/BackupWorkflow.java) (`org.tradinglab.storage.BackupWorkflow`).
2. **Contract.** Implement BackupWorkflow.run by wiring callables to TaskGraph. Prove callback order and that publish never runs following copy or verify failure.
3. **Example.** A failing copy yields snapshot DONE, copy FAILED and subsequent steps BLOCKED.
4. **Hint ladder.** Draw the graph before writing callbacks. Keep actions idempotent at retry boundaries.
5. **Common trap.** Failure status is not durable publication. Handle orphan staging separately.
6. **Stretch.** Model parallel verification by adding keyed per-chunk jobs and one join.

```bash
./mvnw -q -Pexercises -Dtest=Day23ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day23ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Find critical path length in a DAG.

**Pattern and evidence.** Topological DP. Explain cycle detection and nonuniform costs.

1. When should jobs rerun? Follow-up: idempotent publishing.
2. Compare backups and replication. Follow-up: accidental delete.
3. How would distributed word count use a DAG? Follow-up: stragglers.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Route a synthetic backup-window task from architecture to QE and independent review. Retain divergent assumptions and the final evidence.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-23): complete backup scheduler 2h`.
