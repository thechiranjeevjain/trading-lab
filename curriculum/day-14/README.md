# Day 14 — Tue 29 Dec 2026 — Ring buffer (2h)

[Day 13](../day-13/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 15](../day-15/README.md)

## Objectives and prerequisite recap

Use Day 13 bounds and Java visibility rules. Assume one producer and one consumer forever.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Imagine a conveyor belt where the producer places items and the consumer removes them on the other side.

Publish written after storing the item. Publish read after clearing the slot. A matching volatile read supplies the happens-before edge for the array access.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement simple SPSC bounded ring with clear memory ordering; compare queue | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | SPSC publication/reclamation sequence diagram |
| H2 | 20:45–21:45 | Verify wrap-around/full/empty; explain volatile/CAS/happens-before; avoid unsafe MPSC claims; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Correct wrap, full and empty tests plus cross-thread transfer result |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-14). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Ownership, safe publication and the Java Memory Model](../../docs/learning/JVM.md#ownership-and-visibility). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day14ExerciseTest](../../curriculum/src/test/java/org/tradinglab/concurrency/Day14ExerciseTest.java) before editing [SpscRing.java](../../common/src/main/java/org/tradinglab/concurrency/SpscRing.java) (`org.tradinglab.concurrency.SpscRing`).
2. **Contract.** Implement SpscRing put/get with power-of-two masking, full/empty detection and a checked slot lifetime. Capacity includes all slots.
3. **Example.** Capacity two: offer A,B; C rejected; poll A; offer C; poll B,C. Also test signed counter wrap.
4. **Hint ladder.** Write the cross-thread publication and reclamation edges on paper before editing.
5. **Common trap.** Adding producers can cause two writers to reserve the same slot. A volatile counter alone cannot prevent that.
6. **Stretch.** Use JCStress for a separate memory-order experiment or compare CPU cost of spin strategy.

```bash
./mvnw -q -Pexercises -Dtest=Day14ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day14ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Fixed-size circular deque.

**Pattern and evidence.** Index arithmetic. Explain capacity one and wrap without shifting.

1. Where does happens-before occur? Follow-up: plain fields.
2. Why is SPSC restrictive? Follow-up: CAS reservation and publication.
3. How do counters wrap? Follow-up: power-of-two indexing.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use Exercise 41's wrap-around or publication checks in the existing ring-buffer lab and review. Keep TradingLab's SPSC contract for its acceptance suite.

- [41 · SPSC Ring Buffer](../../../TechStudyNotes/Concurrency/src/main/java/org/chijai/practice/problems/Exercise41SpscRingBuffer.java) · [JUnit 41](../../../TechStudyNotes/Concurrency/src/test/java/org/chijai/practice/problems/Exercise41SpscRingBufferTest.java)

<details>
<summary>Review after your attempt</summary>

- [41 · SPSC Ring Buffer reference](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/concurrency/Exercise41SpscRingBuffer.java)

</details>

## AI engineering practice

**H1 · Learning mode.** Implement the SPSC hot loop unaided. Ask for one wraparound counterexample after you can explain the publication order.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-14): complete ring buffer 2h`.
