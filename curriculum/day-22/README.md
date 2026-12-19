# Day 22 — Wed 06 Jan 2027 — Incremental restore (2h)

[Day 21](../day-21/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 23](../day-23/README.md)

## Objectives and prerequisite recap

Use Day 21 manifest and preserve a known-good output during restore.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Only replace the repaired copy once every part is checked.

Verify blocks in manifest order, reject length mismatch, stage beside output and publish atomically. Run in an owned disposable directory and leave old output on any verification failure.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Restore from manifest, verify checksums, safe atomic publish; measure storage saving | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Clean verified restore and dedup ratio |
| H2 | 08:00–09:00 | Corruption validation and cold Java coding II | 00–10 run corruption case · 10–55 unseen Java coding II · 55–60 score and commit | Prior restore preserved, runnable cold solution, changed constraint and score |

## Senior interview rounds

- H2 · 45 min · [Cold Java coding II](../SENIOR_ROUNDS.md#dsa-two)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-22). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Snapshot watermarks, backups and restore evidence](../../docs/learning/DURABILITY.md#snapshots-and-independent-backups). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day22ExerciseTest](../../curriculum/src/test/java/org/tradinglab/storage/Day22ExerciseTest.java) before editing [Restore.java](../../resilience/backup/src/main/java/org/tradinglab/storage/Restore.java) (`org.tradinglab.storage.Restore`).
2. **Contract.** Implement Restore.restore. Prevent writing into the chunk store, verify the declared total and compare repaired bytes.
3. **Example.** Corrupt the final hashed chunk in a test copy. Restore fails and the previous output stays intact.
4. **Hint ladder.** Separate input trust, staging and commit. Test a valid restore before forcing corruption.
5. **Common trap.** Streaming directly into the final filename leaves truncated visible data when a late chunk fails.
6. **Stretch.** Write a recovery drill note with backup age, restore duration and verified bytes.

```bash
./mvnw -q -Pexercises -Dtest=Day22ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day22ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

Use the linked Senior coding II prompt in H2. The earlier DSA drill can be used as a future substitution.

**DSA (20 min in H2).** Longest common contiguous segment of two arrays.

**Pattern and evidence.** DP or binary search with rolling hash and collision check.

1. What does atomic move buy? Follow-up: crash persistence.
2. How does rsync avoid sending blocks? Follow-up: bandwidth vs scan cost.
3. Who verifies backup ownership? Follow-up: restore trust.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Build context from the current manifest and one earlier decision. Drop stale claims and validate reuse and missing chunks independently.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-22): complete incremental restore 2h`.
