# Day 19 — Sun 03 Jan 2027 — Snapshots (4h)

[Day 18](../day-18/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 20](../day-20/README.md)

## Objectives and prerequisite recap

Bring the journal and a point-in-time sequence number.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A checkpoint is a photograph. Catch up by applying everything after the photograph.

The snapshot state and sequence must describe the same cut. Immutable views permit readers to retain them safely. Temporary writes plus atomic publication avoid partial replacement where supported.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Implement versioned state snapshots at sequence N; replay N+1 onward | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Immutable snapshot at sequence N |
| H2 | 08:30–09:30 | Build snapshot map with point-in-time consistency; test concurrent readers and retention | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Retention boundary and concurrent-reader reasoning |
| H3 | 09:30–10:30 | Implement temp-write + atomic publication where supported; verify restore and manifest integrity | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Atomic publication path and loaded snapshot |
| H4 | 10:30–11:30 | Checkpoint 3: crash recovery and snapshot test; mock system coding questions; commit | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Crash-recovery checkpoint score with one failing fixture |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-19). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Snapshot watermarks, backups and restore evidence](../../docs/learning/DURABILITY.md#snapshots-and-independent-backups). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day19ExerciseTest](../../curriculum/src/test/java/org/tradinglab/storage/Day19ExerciseTest.java) before editing [Snapshots.java](../../resilience/snapshots/src/main/java/org/tradinglab/storage/Snapshots.java) (`org.tradinglab.storage.Snapshots`).
2. **Contract.** Implement Snapshots put, at, replay, publish and load. Retain newest K, read floor version, reject sequence gaps, encode stable key order and reject duplicate/trailing data.
3. **Example.** Snapshot 1 has four units; event 2 adds five; restored version 2 has nine.
4. **Hint ladder.** Separate immutable value capture from publication. Test concurrent reads and retention boundaries.
5. **Common trap.** Capturing sequence and mutable state independently can produce a checkpoint that never existed.
6. **Stretch.** Add a versioned envelope with integrity digest and backwards compatibility.

```bash
./mvnw -q -Pexercises -Dtest=Day19ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day19ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (30 min in H2).** Time Based Key-Value Store.

**Pattern and evidence.** Sorted timestamps and floor binary search. Explain out-of-order insertion policy.

1. Why does replay start at N+1? Follow-up: snapshot consistency.
2. How do you publish atomically? Follow-up: which guarantees require directory sync?
3. Why retain snapshots? Follow-up: active readers.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Trace snapshot watermark and replay unaided. Ask for a counterexample involving stale snapshot identity, then verify it locally.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

In the existing H4 checkpoint, use the [test-design prompt](../ASSESSMENTS.md#design-your-own-test) to challenge your first implementation or diagnosis. Keep your own prediction and the evidence from the rerun or trace.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-19): complete snapshots 4h`.
