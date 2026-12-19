# Day 20 — Mon 04 Jan 2027 — Parallel file copy (2h)

[Day 19](../day-19/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 21](../day-21/README.md)

## Objectives and prerequisite recap

Recap file descriptors, short I/O and exclusive ownership of the source copy.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Workers copy different slices into the same output by writing at assigned offsets.

Positional I/O avoids sharing a mutable channel cursor. A read or write may transfer fewer bytes. Preserve existing output until workers finish, validate and publish.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement FileChannel positional read/write in chunks; handle short I/O and failure | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Disjoint offsets and a copy of a bounded sample |
| H2 | 20:45–21:45 | Verify short I/O, binary-search drill and incident story | 00–10 byte/EOF checks · 10–30 DSA · 30–45 write incident/failure story · 45–55 viva and commit · 55–60 break | Byte-equality/EOF trace and a private incident story with recovery evidence |

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/STORAGE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-20). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Snapshot watermarks, backups and restore evidence](../../docs/learning/DURABILITY.md#snapshots-and-independent-backups). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day20ExerciseTest](../../curriculum/src/test/java/org/tradinglab/storage/Day20ExerciseTest.java) before editing [PositionalCopy.java](../../resilience/backup/src/main/java/org/tradinglab/storage/PositionalCopy.java) (`org.tradinglab.storage.PositionalCopy`).
2. **Contract.** Implement PositionalCopy.copy and transfer with bounded workers/scratch, checked EOF, positive chunk size and same-file rejection.
3. **Example.** 1031 bytes with chunk 63 includes an odd final chunk. An empty source replaces existing output with empty output.
4. **Hint ladder.** First solve a single exact-interval copy. Then assign nonoverlapping intervals across workers.
5. **Common trap.** Sharing a ByteBuffer across workers mixes state and data.
6. **Stretch.** Compare serial and 2/4-worker copy on the same input and report page cache effects.

```bash
./mvnw -q -Pexercises -Dtest=Day20ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day20ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Split an array into k blocks minimizing largest workload.

**Pattern and evidence.** Binary search on feasible capacity.

1. Why positional I/O? Follow-up: descriptor lifecycle.
2. How do you handle short writes? Follow-up: false progress.
3. How can a source change escape size validation? Follow-up: snapshot the input.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Retrieve the earlier bounded-queue decision with its source and verify whether it applies to file-copy cancellation. Record what changed.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-20): complete parallel file copy 2h`.
