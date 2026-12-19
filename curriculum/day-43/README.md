# Day 43 — Wed 27 Jan 2027 — Bank FX and backend HLD (2h)

[Day 42](../day-42/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 44](../day-44/README.md)

## Objectives and prerequisite recap

Bring a blank whiteboard, calculator if allowed and the supplied synthetic incident.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Make a design defendable by showing the bottleneck, storage need and strongest competing diagnosis.

Start with a request path and capacity envelope, then pin down failures, recovery and investigation. The Java fixture checks arithmetic and a prescribed ranking, while a human grades the rationale.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Cold HLD — bank FX pricing and execution | 00–05 setup · 05–50 bank pricing/execution HLD · 50–55 evidence and score · 55–60 notes | RFQ-to-hedge board, time and capacity budget, partial-hedge recovery and score |
| H2 | 08:00–09:00 | Cold HLD — unfamiliar multi-tenant backend | 00–05 setup · 05–50 general backend HLD · 50–55 evidence and score · 55–60 notes | Unfamiliar-service board with tenant isolation, scaling, regional failure and score |

## Senior interview rounds

- H1 · 45 min · [Bank FX pricing and execution system design](../SENIOR_ROUNDS.md#fx-hld)
- H2 · 45 min · [Unfamiliar backend system design](../SENIOR_ROUNDS.md#general-hld)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../curriculum/ASSESSMENTS.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-43). Write down the failure or invariant the reading helped clarify.

Use the sizing helper during the HLD and bring the diagnostic reasoning from Day 33. Capture its fixture during the evidence slot.

**Concept companion.** [Cold explanation, a counterexample and the limits of the proof](../../docs/learning/CAPSTONE.md#defend-the-result). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day43ExerciseTest](../../curriculum/src/test/java/org/tradinglab/assessment/Day43ExerciseTest.java) before editing [DesignMath.java](../../curriculum/src/main/java/org/tradinglab/assessment/DesignMath.java) (`org.tradinglab.assessment.DesignMath`).
2. **Contract.** Implement DesignMath retentionBytes and prioritize. Use precedence blocked>=4, majorGcMillis>=100, pageFaultDelta>=1000, runnable>=4 with CPU>=90, else insufficient. Draw the HLD before editing.
3. **Example.** 100 events/s × 100 B × 86400 s × 2 copies = 1728000000 bytes. Twelve blocked threads suggests inspect monitor contention first.
4. **Hint ladder.** Write units before multiplication. Separate symptoms, hypothesis, test and remediation in the incident.
5. **Common trap.** An observed CPU average alone can obscure contention or single-core saturation.
6. **Stretch.** Estimate backup catch-up time at two offered rates and one measured restore rate.

```bash
./mvnw -q -Pexercises -Dtest=Day43ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day43ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Capture the HLD whiteboard, the DSA time and the diagnosis for the incident fixture before reading the rubric.

## DSA and viva

The full cold DSA rounds run on Days 12 and 22, and the incident mock runs on Day 33. Day 43 uses both hours for HLD. The drill below is an alternate prompt for later review.

**DSA (timed assessment or short debrief after the primary mock).** Timed cheapest flights with at most K stops.

**Pattern and evidence.** Layered shortest path. Record why a node alone is insufficient state.

1. Where does throttling sit? Follow-up: retry storm.
2. How do you prove a root cause? Follow-up: thread dump plus JFR.
3. Which failure recovers within RTO? Follow-up: partition and primary loss.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Closed book.** Defend the HLD and its capacity estimates unaided. In the scheduled debrief, ask a reviewer for one changed constraint and check its effect.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-43): complete hld dsa and debugging 2h`.
