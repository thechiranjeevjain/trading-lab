# From TradingLab to interview and team performance

Use this playbook for senior Java/backend and electronic-trading IC roles. The [readiness audit](SENIOR_READINESS.md) maps topics and role coverage. This page describes what to produce yourself, what an interviewer can challenge, and how to use the same habits after joining a team.

## Assessment

**Strongest differentiator.** TradingLab gives you a complete order lifecycle you can explain from the caller’s intent through synchronous risk, durable settlement, failover and downstream effects. It also gives you an independent bank FX path from quote to hedge. A single learner-authored change with a reproducible failure trace is a stronger interview example than a tour of all the modules. [Day 41 capstone](../../curriculum/day-41/README.md) · [Bank FX design round](../../curriculum/SENIOR_ROUNDS.md#fx-hld)

**Immediate gap.** The local tracker showed zero recorded study sessions and zero senior-round attempts during this audit. The reference build and selected integration results are repository evidence. Assess your ability from your own timed work, explanations, and observed outputs. Add previously completed work only when you have actual evidence or can label it as reported. [Progress tracker](../../curriculum/PROGRESS.md) · [Repository validation](../../VALIDATION.md)

**Hiring lens.** Practise coding, design, and behavioural judgment as separate interview signals. Use the relevant technical and behavioural evidence for the actual loop. Amazon’s senior interview guide is one example of a loop that assesses both. [Amazon SDE III interview guide](https://atoz.amazon/en-us/jobs/hiring-process/interview-prep/software-development-engineer-iii)

## Turn the existing hours into evidence

Use the scheduled blocks below. Put each artifact in the evidence or handoff time already assigned to that block. The 45-day, 114-hour calendar remains the schedule.

| Signal to demonstrate | Where to practise | What to be able to show |
| --- | --- | --- |
| Independent Java coding | [Day 12 H4](../../curriculum/day-12/README.md), [Day 22 H2](../../curriculum/day-22/README.md), [Day 42](../../curriculum/day-42/README.md) | Solve cold in a blank editor. State the simplest correct approach, code, add your own tests, and handle a changed constraint. Examples include a blocked graph node, interrupted queue worker, or short positional write. Preserve the first attempt and the retry. |
| Safe change to an existing service | [Day 24 H2](../../curriculum/day-24/README.md), [Day 26 H3](../../curriculum/day-26/README.md) | Show a small compatibility diff, old and new contract tests, a numeric or observable rollback trigger, an executed SQL query plan, and the database-commit/offset-ack failure window. Write one review comment that explains a risk and the test that would settle it. |
| Low-latency judgment | [Day 16](../../curriculum/day-16/README.md), [Day 17](../../curriculum/day-17/README.md), [Day 27](../../curriculum/day-27/README.md) | Predict the effect of a change, hold workload and JVM settings constant, compare p50, p99, throughput and allocation, then explain a limitation. Bring one thread or allocation observation and one case where the change fails to help. |
| Trading and correctness | [Day 25 H4](../../curriculum/day-25/README.md), [Day 28](../../curriculum/day-28/README.md), [Day 41](../../curriculum/day-41/README.md) | Trace a feed sequence, a client order ID, a leader epoch and a consumer event ID separately. Show one new-order rejection during stale data, the original receipt after retry, one settlement and one durable Kafka consumer effect on the chosen track. |
| Ownership in a failure | [Day 33 H4](../../curriculum/day-33/README.md), [Day 37 H2](../../curriculum/day-37/README.md) | Give a short incident update with user impact, observed evidence, two hypotheses, the next discriminating check, a mitigation owner and a recovery signal. Show one rollback check and one prevention action. Label the scenario as a local simulation. |
| Design transfer and leadership | [Day 40 H4](../../curriculum/day-40/README.md), [Days 43–45](../../curriculum/day-43/README.md) | Draw bank FX design and an unfamiliar backend from blank paper. State the sizing assumptions and the boundary that owns each invariant. Revise the design when a requirement changes. Bring a decision memo and real examples of ownership, influence, mentoring and failure recovery. |

**Readiness rule.** Use each round’s existing **9/12 and critical-check** bar. Keep four kinds of evidence distinct in your notes: guided attempt, cold pass, cold transfer with a changed requirement, and a result a reviewer reproduced. For an essential interview round, run a cold attempt and a changed-requirement check before treating it as reliable. Record actual assistance, timing, and the smallest remaining miss. [Senior round rubrics](../../curriculum/SENIOR_ROUNDS.md) · [Engineering journal](../engineering-journal/README.md)

### Bring one deep dive and six real examples

Use the Day 41 handoff for a **one-page, reproducible case study**. Include a simple sequence diagram, the invariant and failure model, the learner diff you wrote, the exact command, observed results, and one limit. Ask a reviewer to run it using only the brief. During the oral, have them move the failure from after commit to before commit and ask you to predict what the retry should observe, which identity stays stable, and what assertion must change. For a backend role, use Day 24’s compatibility change and Day 26’s duplicate-delivery boundary as the lead example. For a trading role, lead with the failure trace or the RFQ-to-hedge path according to the team’s remit. [Portfolio handoff rubric](../../curriculum/SENIOR_ROUNDS.md#portfolio-handoff)

Use the existing H2 story preparation and Day 44 to rehearse **six real examples**: ownership, design trade-off, incident or failure, influence or disagreement, mentoring, and ambiguous delivery. For each, describe the problem, your personal decision and alternative, how the team worked together, the verified result, and what you changed afterward. Keep undisclosed figures and private examples in your private notes. Label your TradingLab example as a synthetic project and use it to back up what you can demonstrate today. [Hiring manager template](HIRING_MANAGER.md) · [Story preparation slots](../../curriculum/SENIOR_ROUNDS.md#story-preparation)

For AI-assisted work, keep an unaided attempt first. In Day 40’s AI evaluation slot, compare a baseline and assisted workflow on the same acceptance criteria. Bring one suggestion you rejected and show the evidence that changed your judgment. Discuss elapsed time, rework and verification using the actual paired data. Apply the interview or team’s tool and data rules. [AI engineering round](../../curriculum/SENIOR_ROUNDS.md#ai-engineering) · [AI harness](../../ai-harness/README.md)

## First 90 days on a team

Treat these as conversation points with your manager and team. Agree on what success looks like for the actual service and scope.

| Period | What to do | What to leave behind |
| --- | --- | --- |
| **Days 1–10** | Pair with a service owner and follow one real workflow through caller, state owner, downstream effects, alerts and deployment. Learn the failure escalation route and the local definition of ready. Bring an annotated diagram back to the owner to correct. | A verified service walkthrough, a short list of open questions, and an agreed small first change. [GitLab developer onboarding example](https://handbook.gitlab.com/handbook/engineering/workflow/developer-onboarding/) |
| **Days 11–30** | Deliver a narrow, useful change with someone who knows the service. Confirm acceptance, add a regression test, get a review, and follow the release through the team’s smoke or monitoring checks. Surface blockers early with one proposed next decision. | A reviewable diff, tests, a verified rollout result, and a one-paragraph update a teammate can understand. [Google’s code review guide](https://google.github.io/eng-practices/review/reviewer/looking-for.html) |
| **Days 31–60** | Own one bounded outcome the team cares about, such as fewer false alerts, safer recovery, or a shorter routine diagnosis. Agree on a baseline and success signal. Shadow on-call or rehearse a failure with an owner and follow the team’s change process. | Before/after evidence with the conditions recorded, demonstrated recovery or rollback, and a follow-up action with an owner. [Google SRE postmortem practices](https://sre.google/workbook/postmortem-culture/) |
| **Days 61–90** | Make the improvement easy for another engineer to repeat. Pair through the runbook or test, ask the teammate to operate it independently, then incorporate their feedback. Review impact and remaining risks with your manager. | A reusable test, runbook or dashboard improvement someone else has used, plus a clear follow-up decision. |

For a trading team, ask who can confirm whether an order executed after a lost acknowledgement and where reconciliation happens. For a general backend team, trace the same problem through an API idempotency key, a database transaction and the consumer’s acknowledgement. The transferable habit is to identify the authoritative state and prove what recovery does before making a change.

## Start with Day 01

Use the existing Day 01 diagnostic and practice blocks. In a blank editor or on paper, sketch an Order and a Trade, annotate the units, and write down the valid and rejected cases you expect. Choose an overflow case and an invalid trade identity case. Read the learner acceptance test, make the smallest change, rerun it, and explain which invariant each case demonstrates.

Record the exact command, first observed result, next result, and whether you needed a hint. This is your baseline for how much you can do unaided. [Day 01](../../curriculum/day-01/README.md) · [Baseline diagnostic](../../curriculum/ASSESSMENTS.md#baseline-diagnostic)
