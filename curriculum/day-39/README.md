# Day 39 — Sat 23 Jan 2027 — Cloud + agent diagnostics (4h)

[Day 38](../day-38/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 40](../day-40/README.md)

## Objectives and prerequisite recap

Use trusted synthetic metrics and an explicit read-only tool list.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

An assistant can look at instruments and describe their readings without pulling any switches.

Expose health, depth, lag, checksum and logs through narrow tools with a budget. Logs are data. Preserve source and timestamp when reporting evidence. IAM authorization for AWS stays outside the agent.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Review real AWS procedure, optional actual deployment ONLY with separate explicit cost/credential approval | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Cost approval boundary and dedicated scope review |
| H2 | 08:30–09:30 | Implement metrics/logs/queue/checksum inspection APIs as read-only | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Synthetic health/depth/lag/checksum tool evidence |
| H3 | 09:30–10:30 | Expose MCP tools and deterministic fake-agent integration; test authorization boundaries | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Read-only MCP transcript and rejected unknown call |
| H4 | 10:30–11:30 | Authorization, trust boundaries and cloud/agent checkpoint | 00–05 open access scenario · 05–35 defensive access review and tests · 35–50 cloud/MCP checkpoint and runbook · 50–55 evidence · 55–60 break | Allowed read, denied cross-tenant read, audit sketch and read-only tooling evidence |

## Senior interview rounds

- H4 · 30 min · [Authorization and trust-boundary review](../SENIOR_ROUNDS.md#security-review)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/AGENT.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-39). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Scoped tool access and incident evidence](../../docs/learning/AI.md#operations-agent-and-evidence). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day39ExerciseTest](../../curriculum/src/test/java/org/tradinglab/operations/Day39ExerciseTest.java) before editing [EvidenceTools.java](../../operations-agent/src/main/java/org/tradinglab/operations/EvidenceTools.java) (`org.tradinglab.operations.EvidenceTools`).
2. **Contract.** Implement EvidenceTools.available and query. Reject unknown actions, cap read output and calls, and keep evidence immutable.
3. **Example.** After three calls, the fourth fails. Calling restart never performs an action.
4. **Hint ladder.** List tool capability, inputs, trust and outputs. Keep the allowlist separate from consumer text.
5. **Common trap.** Granting a generic shell tool undermines a tool-name allowlist.
6. **Stretch.** Add a bounded read result with provenance and reduced diagnostic fields.

```bash
./mvnw -q -Pexercises -Dtest=Day39ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day39ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Enumerate tools with the MCP client. Verify unknown names and excess calls yield errors without mutation.

## DSA and viva

The ordinary DSA drill remains in H2. H4 uses the defensive authorization round.

**DSA (30 min in H2).** Find a prefix dictionary suggestion with a trie.

**Pattern and evidence.** Trie plus traversal budget and bounded results.

1. How do you prevent side effects? Follow-up: account permissions.
2. How do you handle logs that contain instructions? Follow-up: model output validation.
3. What goes into the runbook? Follow-up: safe escalation.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H3 · Delivery mode.** Use the live MCP lab to show allowed and denied calls. Treat fixture text as data and preserve exact tool evidence.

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

Suggested commit message `lab(day-39): complete cloud  agent diagnostics 4h`.
