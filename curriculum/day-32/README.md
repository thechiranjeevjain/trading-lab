# Day 32 — Sat 16 Jan 2027 — Distributed failure lab (4h)

[Day 31](../day-31/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 33](../day-33/README.md)

## Objectives and prerequisite recap

Use the replica, WAL and fencing model. Agree on the failure start and measured recovery endpoint.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

After a failure, ask how much work is missing and how long users waited.

RPO in missing acknowledged events is a lab proxy for normal time-based recovery objectives. RTO ends at validated service, not at process start. A network partition forces availability choices under your ack policy.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Run primary/replica demo and simulate disconnect/slow consumer | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Primary-only ack and disconnected replica baseline |
| H2 | 08:30–09:30 | Test crash/replay, split-brain protection assumptions, RPO/RTO; document limits | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Replayed watermark, lost acks and measured service recovery |
| H3 | 09:30–10:30 | Cold HLD — resilient backup and restore | 00–05 open the prompt · 05–50 storage HLD and changed requirement · 50–55 grade and save board · 55–60 break | Backup/restore board with sizing, RPO/RTO, tenant isolation and metadata failure |
| H4 | 10:30–11:30 | Closed-book Rubrik coding: scheduler or positional file-copy; DSA; review actual project story | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Timed coding checkpoint output and private project story evidence |

## Senior interview rounds

- H3 · 45 min · [Backup and restore system design](../SENIOR_ROUNDS.md#storage-hld)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-32). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Quorum and the failure model](../../docs/learning/FAILOVER.md#replication-and-quorum). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day32ExerciseTest](../../curriculum/src/test/java/org/tradinglab/resilience/Day32ExerciseTest.java) before editing [RecoveryBudget.java](../../resilience/replication/src/main/java/org/tradinglab/resilience/RecoveryBudget.java) (`org.tradinglab.resilience.RecoveryBudget`).
2. **Contract.** Implement RecoveryBudget.evaluate and execute the disconnected secondary run. Record observed maxima and assumptions.
3. **Example.** Acknowledge 10, recover 8, and reopen in 600ms. With max loss 1, the result fails even if 600ms meets time.
4. **Hint ladder.** Make a timeline with ack line, replica line and restore verification. Keep the failed fixture.
5. **Common trap.** Comparing current unacknowledged events to recovered count overstates or misstates the loss.
6. **Stretch.** Compare a second disconnection during restore to the baseline timeline.

```bash
./mvnw -q -Pexercises -Dtest=Day32ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day32ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Disconnect the lab replica, recover it, and record actual lost acknowledged events and time to restore service.

## DSA and viva

**DSA (30 min in H2).** Find strongly connected components or explain Kosaraju.

**Pattern and evidence.** DFS finishing order and reverse graph.

1. What are your RPO/RTO units? Follow-up: which users observe service?
2. When does split brain occur? Follow-up: fencing.
3. How do you size independent backup? Follow-up: copy window bandwidth.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Ask the architect to propose a quorum failure and QE to define a failing check. Diagnose the minimum reproducible local trace.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-32): complete distributed failure lab 4h`.
