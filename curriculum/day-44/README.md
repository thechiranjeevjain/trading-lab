# Day 44 — Thu 28 Jan 2027 — Hiring manager and behavioural (2h)

[Day 43](../day-43/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 45](../day-45/README.md)

## Objectives and prerequisite recap

Bring two real work examples in a private local note and replace identifiers with approved abstractions.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Explain something you personally did, the choices you faced and what actually happened.

A senior interview distinguishes personal ownership and team work, decision evidence, rollout, incidents and coaching. Use verifiable metrics when disclosable or clearly describe qualitative results.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Prepare six truthful stories and two project deep dives | 00–10 pick relevant examples · 10–30 sharpen six stories · 30–45 rehearse two project deep dives · 45–55 check evidence and team ownership · 55–60 break | Six private story prompts, two defensible project narratives and disclosable evidence |
| H2 | 08:00–09:00 | Hiring-manager, behavioural and project deep-dive round | 00–05 open hiring scenario · 05–50 behavioural and project deep dive · 50–55 score, fit and recruiter follow-up · 55–60 notes | HM score, truthful outcome evidence, technical trade-off and next action |

## Senior interview rounds

- H2 · 45 min · [Hiring-manager and behavioural loop](../SENIOR_ROUNDS.md#behavioural)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/interviews/HIRING_MANAGER.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-44). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Cold explanation, a counterexample and the limits of the proof](../../docs/learning/CAPSTONE.md#defend-the-result). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day44ExerciseTest](../../curriculum/src/test/java/org/tradinglab/assessment/Day44ExerciseTest.java) before editing [StoryChecklist.java](../../curriculum/src/main/java/org/tradinglab/assessment/StoryChecklist.java) (`org.tradinglab.assessment.StoryChecklist`).
2. **Contract.** Fill the two story templates, mock a 45-minute loop and implement StoryChecklist.missing using context, ownership, decision, alternative, outcome, evidence and lesson. Truth is graded orally.
3. **Example.** An empty ownership or evidence field makes a story incomplete even if a polished summary exists.
4. **Hint ladder.** Write evidence at the same time as the outcome. Mark confidential values explicitly withheld.
5. **Common trap.** Avoid claiming results for work you observed but did not own.
6. **Stretch.** Practice one counterfactual where a reasonable alternative would win.

```bash
./mvnw -q -Pexercises -Dtest=Day44ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day44ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Write the two stories privately. The automated check evaluates field presence. The mock interviewer evaluates authenticity and role ownership.

## DSA and viva

**DSA (timed assessment or short debrief after the primary mock).** Design a simple bounded retry schedule verbally after the mock.

**Pattern and evidence.** Backoff math and explicit termination.

1. What did you own? Follow-up: what did the team own?
2. Which alternative did you reject? Follow-up: measurable signals.
3. How did you respond to an incident? Follow-up: change and coaching.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Closed book.** Tell an ownership story without AI assistance. Use the debrief to separate your decisions, observed results and tool contributions.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-44): complete hiring manager and behavioural 2h`.
