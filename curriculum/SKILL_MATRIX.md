# Skills and interview coverage

Use the dashboard's [competency checklist](COMPETENCIES.json) for the 48 technical and AI evidence tasks. The matrix below maps those skills to the existing senior rounds.

The named rounds are practice categories. Confirm actual interview formats with a recruiter. Each row names a kit of evidence for discussion.

Use the [senior rounds](SENIOR_ROUNDS.md) for timed prompts and evidence. The [senior engineering readiness audit](../docs/interviews/SENIOR_READINESS.md) records the integration rationale and role calibration.

| Round | Lessons | Acceptance evidence | Mock |
|---|---|---|---|
| Recruiter / outreach | 01, 04, 06–15, 44 | Role-fit pitch and defensible resume claims | [15-minute recruiter round](SENIOR_ROUNDS.md#recruiter) |
| OA / DSA | 12 H4, 15 H2, 22 H2 | Two cold attempts and two runnable OA submissions | [Coding I](SENIOR_ROUNDS.md#dsa-one), [OA](SENIOR_ROUNDS.md#online-assessment), [Coding II](SENIOR_ROUNDS.md#dsa-two) |
| Systems coding I | 11–15, 23, 42 | [DAG and file-copy exam](../curriculum/src/test/java/org/tradinglab/assessment/Day42ExerciseTest.java), pool rejection and interrupt evidence | DAG scheduler, bounded queue, group fairness follow-up |
| Systems coding II | 18–23, 32, 42 | [Positional I/O](../curriculum/src/test/java/org/tradinglab/storage/Day20ExerciseTest.java), snapshot/recovery trace | File copier or versioned snapshot map |
| LLD, Java service / Spring and review | 24, 28 | Compatibility diff, explicit failure handling, course and candidate-authored tests | [API change](SENIOR_ROUNDS.md#lld-api-review), [service fluency](SENIOR_ROUNDS.md#java-service) |
| SQL / messaging | 26 H3 | Query plans, duplicate-transaction trace and crash window | [PostgreSQL and messaging round](SENIOR_ROUNDS.md#sql-messaging) |
| Debugging / OS / JVM | 13–18, 30–33, 43 | [JVM sample](../curriculum/src/test/java/org/tradinglab/benchmarks/Day16ExerciseTest.java), JFR or thread dump, [fault fixture](../curriculum/src/test/java/org/tradinglab/assessment/Day43ExerciseTest.java) | Identify monitor, GC, paging or queue hypothesis and verify |
| FX / exchange | 01–10, 24–30, 41 | [RFQ](../curriculum/src/test/java/org/tradinglab/bank/Day08ExerciseTest.java), signed cash and [capstone](../curriculum/src/test/java/org/tradinglab/application/Day41ExerciseTest.java) | Price-time, quote expiry, limits, hedge, FIX session |
| HLD / distributed storage | 32 H3, 43 H1/H2 | Three boards with requirements, sizing, security, cost and recovery | [Storage](SENIOR_ROUNDS.md#storage-hld), [bank FX](SENIOR_ROUNDS.md#fx-hld), [generic backend](SENIOR_ROUNDS.md#general-hld) |
| Operations, defensive security and AI | 33, 37, 39, 40 | Incident and rollout evidence, cross-tenant negative test, bounded AI evaluation | [Incident](SENIOR_ROUNDS.md#production-incident), [rollout](SENIOR_ROUNDS.md#release-rollback), [authorization](SENIOR_ROUNDS.md#security-review), [AI](SENIOR_ROUNDS.md#ai-engineering) |
| Leadership, hiring manager and take-home | 40, 41, 44 | Alignment memo, reviewable handoff, six private stories and two project deep dives | [Technical lead](SENIOR_ROUNDS.md#tech-lead), [handoff](SENIOR_ROUNDS.md#portfolio-handoff), [HM](SENIOR_ROUNDS.md#behavioural) |
| Capstone | 41, 45 | [Inventory restore test](../curriculum/src/test/java/org/tradinglab/application/Day41ExerciseTest.java) and [final gate](../curriculum/src/test/java/org/tradinglab/assessment/Day45ExerciseTest.java) | Book→bank→hedge→restore walkthrough plus one failure trace |
