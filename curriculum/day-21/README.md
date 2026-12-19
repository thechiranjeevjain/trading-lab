# Day 21 — Tue 05 Jan 2027 — Backup and checksums (2h)

[Day 20](../day-20/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 22](../day-22/README.md)

## Objectives and prerequisite recap

Bring a stable file copy and define one reproducible chunk size.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Keep one copy of each distinct block, and store an ordered list of block IDs for each backup.

A SHA-256 digest addresses bytes; a manifest stores sequence, length and original byte count. Content integrity checks do not by themselves authenticate the manifest source.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement chunk hashing, manifest and content-addressed dedup in disposable store | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Repeated chunk hash/size table and persisted manifest |
| H2 | 20:45–21:45 | Test repeated backup, changed chunk, corruption detection; DSA hash/rolling-hash discussion; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Corrupt manifest or chunk rejected and unique chunk count |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-21). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Snapshot watermarks, backups and restore evidence](../../docs/learning/DURABILITY.md#snapshots-and-independent-backups). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day21ExerciseTest](../../curriculum/src/test/java/org/tradinglab/storage/Day21ExerciseTest.java) before editing [ChunkStore.java](../../resilience/backup/src/main/java/org/tradinglab/storage/ChunkStore.java) (`org.tradinglab.storage.ChunkStore`).
2. **Contract.** Implement ChunkStore backup, verify, digest, publishManifest and loadManifest. Validate digest shape and length, dedup unchanged blocks and reject bad bytes or path traversal. Persist the order and lengths of chunks in a bounded versioned manifest, checksum the payload and stage then atomically publish it. This manifest uses a 16-byte header (int version 1, long original length, int chunk count), 36 bytes per entry (32 raw SHA-256 bytes, int chunk length), then a 32-byte SHA-256 of the entire header and entries.
3. **Example.** [1,2,1,2,3] at size 2 stores two distinct chunks. Changing only the second pair creates a third.
4. **Hint ladder.** Verify input paths and decide which fields belong to the manifest versus chunk.
5. **Common trap.** Backup success without restore verification can mask a corrupted existing chunk.
6. **Stretch.** Compare fixed boundaries against rolling-hash chunking after a prefix insertion.

```bash
./mvnw -q -Pexercises -Dtest=Day21ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day21ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Find repeated length-k sequences.

**Pattern and evidence.** Rolling hash plus equality confirmation. Discuss collision handling.

1. What does the checksum guarantee? Follow-up: authenticated manifest.
2. How do you reclaim unreferenced blocks? Follow-up: in-progress backups.
3. Why independent backups? Follow-up: shared failure domain.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Have QE propose one checksum or restore fault against lab-owned copies. Reproduce the failure before proposing any retry.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-21): complete backup and checksums 2h`.
