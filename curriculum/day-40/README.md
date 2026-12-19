# Day 40 — Sun 24 Jan 2027 — Agentic AI (4h)

[Day 39](../day-39/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 41](../day-41/README.md)

## Objectives and prerequisite recap

Start with the deterministic tool results from Day 39, then try a bounded synthetic incident.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

The assistant proposes what might be wrong and points to the measured clues.

Differentiate lack of evidence from normal operation. Claims require observable inputs, confidence limits and competing hypotheses. Store only synthetic evidence and keep execution capabilities outside the model.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Integrate optional Spring AI/local Ollama; implement evidence-based diagnostic workflow | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Rule-based baseline and optional local-model comparison |
| H2 | 08:30–09:30 | Inject safe latency scenario and verify diagnosis against facts; test hallucination/missing data | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Malformed/missing evidence and safe latency trace |
| H3 | 09:30–10:30 | Add read-only MCP tool contracts, error handling, tool limits and human approval for remediation | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Read-only tool schema and human approval flow |
| H4 | 10:30–11:30 | Technical lead alignment and AI-assisted engineering evaluation | 00–05 open scenario · 05–30 leadership and stakeholder round · 30–50 compare diagnostic outputs · 50–55 log both rounds · 55–60 break | Decision memo with owners, triage evaluation and one unsupported claim |

## Senior interview rounds

- H4 · 25 min · [Technical leadership and alignment](../SENIOR_ROUNDS.md#tech-lead)
- H4 · 20 min · [AI-assisted engineering judgement](../SENIOR_ROUNDS.md#ai-engineering)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/AGENT.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-40). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Verification, review and independent judgment](../../docs/learning/AI.md#engineering-harness). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day40ExerciseTest](../../curriculum/src/test/java/org/tradinglab/operations/Day40ExerciseTest.java) before editing [Triage.java](../../operations-agent/src/main/java/org/tradinglab/operations/Triage.java) (`org.tradinglab.operations.Triage`).
2. **Contract.** Implement Triage.assess. Recognize storage integrity first; queue depth at least 64; lag at least 100; distinguish unknown inputs from no signal. Recommend inspection or explicit approval for recovery only.
3. **Example.** Checksum false yields a storage hypothesis with approval required. A bogus log string supplies no trusted data.
4. **Hint ladder.** Validate typed observations first and compare thresholds. Prove no write interface is present.
5. **Common trap.** A plausible invented reason can distract from the real incident evidence.
6. **Stretch.** Optionally compare an Ollama response with rule output using a fixed checklist.

```bash
./mvnw -q -Pexercises -Dtest=Day40ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day40ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Try valid, missing and malformed evidence. Compare the deterministic report with the optional model and retain observed inputs.

## DSA and viva

**DSA (30 min in H2).** Edit distance on short strings with insert/delete/replace.

**Pattern and evidence.** Dynamic programming with base cases and memory compression.

1. How would you grade diagnosis? Follow-up: false positives.
2. When should the agent abstain? Follow-up: missing or conflicting data.
3. How do humans approve remediation? Follow-up: stale authorization.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use the existing H2 DSA block for edit distance and its review.

<details>
<summary>Review after your attempt</summary>

- [Edit distance](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/day9/dp/session2/EditDistance.java#L817)

</details>

## AI engineering practice

**H4 · Delivery mode.** Use the existing AI judgement timebox to compare two diagnostic outputs, run the gate fixtures, and record false claims, time and tokens when shown.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-40): complete agentic ai 4h`.
