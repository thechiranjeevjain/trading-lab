# Day 18 — Sat 02 Jan 2027 — WAL & durability (4h)

[Day 17](../day-17/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 19](../day-19/README.md)

## Objectives and prerequisite recap

Recap sequences and write the difference between append, simulated commit, and acknowledgement.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Write the change in a notebook before saying you saved it. Torn last pages need special handling.

A frame contains sequence, value and CRC32C. Force before returning durable acknowledgement; unknown outcomes require an ID lookup before retry. Complete corrupt frames fail closed. Assume a single writer and disclose directory sync limits.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Define event schema, binary/text journal and sequence numbers; append and checksum | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Frame layout and forced append sequence |
| H2 | 08:30–09:30 | Implement replay and truncated-tail distinction; journal committed before durable ack | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Short-tail and full-frame CRC outputs |
| H3 | 09:30–10:30 | Crash/restart a disposable local demo; verify invariant and state equivalence | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Disposable WAL before/after restore and valid prefix |
| H4 | 10:30–11:30 | Solve DSA snapshot-array pattern; viva on fsync vs append, page cache, RPO/RTO | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Snapshot-array trace and page-cache viva notes |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-18). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Commit, acknowledgment and crash windows](../../docs/learning/DURABILITY.md#commit-and-acknowledgement). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day18ExerciseTest](../../curriculum/src/test/java/org/tradinglab/storage/Day18ExerciseTest.java) before editing [Journal.java](../../resilience/journal/src/main/java/org/tradinglab/storage/Journal.java) (`org.tradinglab.storage.Journal`).
2. **Contract.** Implement Journal.read and append, including bounded frame reads, truncated tail reporting, gap/corruption detection and repair before next valid append.
3. **Example.** After one 24-byte frame plus 3 bytes, recover one event and flag truncation. Repair before writing event two.
4. **Hint ladder.** Classify end-of-file at boundary, incomplete tail, and bad complete frame separately.
5. **Common trap.** Throwing out every bad final checksum as a torn tail can silently lose a durable acknowledgement.
6. **Stretch.** Sketch command receipts, durable group commit and directory-entry persistence.

```bash
./mvnw -q -Pexercises -Dtest=Day18ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day18ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the disposable-tail lab after the tests. Corrupt a copy and distinguish truncation from invalid checksum.

## DSA and viva

**DSA (30 min in H2).** Snapshot Array predecessor lookup.

**Pattern and evidence.** Per-index version history with binary search and repeated writes at one version.

1. Append vs fsync? Follow-up: page cache.
2. Why sequence and checksum? Follow-up: duplicate requests.
3. What happens if force fails? Follow-up: ack uncertainty.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** After writing the WAL invariant, give QE a committed-before-ack scenario. Hand the resulting evidence to a separate review session.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-18): complete wal  durability 4h`.
