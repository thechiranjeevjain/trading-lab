# Senior interview rounds

The rounds use existing slots in the [45-day, 114-hour timetable](SEMESTER.md). Before you start a cold round, open the prompt and a blank editor or whiteboard. The day exercises and the rounds have their own rubrics.

Score each listed criterion 0 (unmet), 1 (partial) or 2 (met). At least 9/12 and the critical check are required for a pass. Log the actual date, evidence, and next action, and retain every retry. Use the isolated environment for SQL, defensive security and operational practice.

## Story preparation

Use Day 06 H2 for ownership, Day 09 H2 for influence or conflict, Day 13 H2 for mentoring, Day 20 H2 for incident or failure, Day 27 H2 for an architecture trade-off and Day 34 H2 for ambiguity and delivery. Day 44 H1 turns two of these into project deep dives. For each story include your actions, an alternative, the observed outcome and the lesson. Use disclosable facts and keep personal notes private.

## Recruiter

**Recruiter and role fit** · [Day 04](day-04/README.md) H4 · 15 minutes

Spend 5 minutes on a senior backend or e-trading pitch, 5 on three claims you can defend, and 5 on role, notice period and round-format questions. Use a peer or record a dry run. Record scope you personally owned and one result you can substantiate. Use the existing private tracker.

**Evidence.** 90-second pitch, three defensible claims, and a recruiter question list.

**Critical check.** Claims reflect actual work and known facts.

**Six scoring criteria.** Role fit, Concise pitch, Personal ownership, Outcome evidence, Questions on format, Clear next step.

## DSA one

**Cold Java coding I** · [Day 12](day-12/README.md) H4 · 45 minutes

Given directed edges between named services, a start, a goal, and a blocked service, return a shortest permitted path as a list. Exclude the blocked node and handle cycles. Return empty if unreachable. S→A, S→B, A→G, B→G with A blocked returns [S,B,G]. Include start = goal. After your first solution, require the lexicographically smallest path among shortest safe paths. Code and test in the blank editor.

**Evidence.** Runnable Java, two candidate-authored tests, timing, and one changed constraint.

**Critical check.** Correct path or unreachable result for all stated cases.

**Six scoring criteria.** Clarification, Algorithm, Correctness, Own tests, Complexity, Changed constraint.

## Online assessment

**Two-problem online assessment** · [Day 15](day-15/README.md) H2 · 60 minutes

Problem A. Events are half-open intervals [start,end) in arbitrary order. Compute the minimum number of workers required, with reuse when one finishes exactly as another starts. Empty input needs zero workers. [[1,3],[3,5],[2,4]] needs two. Valid intervals satisfy start < end.

Problem B. Count nonempty contiguous subsequences whose signed integer values sum to a target. [1,-1,1] with target 1 has three. Handle repeated values, target zero, empty input and wide cumulative totals. Explain the result type. Use the split clock from the hour plan.

**Evidence.** Two runnable submissions, edge-case checks, and the elapsed time for each.

**Critical check.** Both outputs pass the stated samples and edge cases.

**Six scoring criteria.** Problem A method, Problem A correctness, Problem B method, Problem B correctness, Tests and complexity, Time management.

## DSA two

**Cold Java coding II** · [Day 22](day-22/README.md) H2 · 45 minutes

Given nonnegative int trade sizes and a nonnegative risk budget, return the maximum length of a contiguous run whose sum fits. Return 0 if no acceptable nonempty run exists. [2,1,0,3,1] with budget 4 returns 3. Include zeros, empty input and a size larger than the budget. Discuss how allowing negatives affects your invariant.

**Evidence.** Runnable Java, own boundary and duplicate tests, and the changed-constraint discussion.

**Critical check.** Correct window boundaries under the original assumptions.

**Six scoring criteria.** Clarification, Invariant, Correctness, Own tests, Complexity, Changed constraint.

## LLD API review

**Low-level design, API change and code review** · [Day 24](day-24/README.md) H2 · 45 minutes

An existing trade read API accepts an explicit legacy date format, DD-MM-YYYY. Add an ISO opt-in, YYYY-MM-DD, during a compatibility window. Normalize to a domain date and reject malformed or impossible dates, including years outside 0001–9999. Keep the legacy contract available. Decide how the client opts in and how to reverse rollout.

Use the [learner starter](../curriculum/src/main/java/org/tradinglab/assessment/VersionedTradeDate.java) and [acceptance tests](../curriculum/src/test/java/org/tradinglab/assessment/SeniorApiContractExerciseTest.java). Run `.\mvnw.cmd -q -Pexercises -Dtest=SeniorApiContractExerciseTest test` in PowerShell or the equivalent `./mvnw`. Add one candidate-authored test. Review Spring boundaries, coupling, compatibility and dependency failure. Include one concrete code-review comment and a merge/rollback decision.

**Evidence.** Contract, code and tests for old/new and invalid inputs, review note, and rollback trigger.

**Critical check.** Old clients still work and ambiguous or invalid input fails explicitly.

**Six scoring criteria.** Requirements, Object and API boundaries, Compatibility, Implementation, Contract tests, Review and rollback.

## Trading connectivity

**E-trading protocol and recovery** · [Day 25](day-25/README.md) H4 · 25 minutes

Disconnect after FIX report sequence 7. On reconnect you get repeated 7, then 9. Report 8 was a partial hedge fill; meanwhile a client retries an expired RFQ. Trace channel sequence, business request ID and execution ID. Recover and reconcile quantities without a second booking. Name the condition that requires an operator. [Local FIX lab](../docs/runbooks/INTEGRATIONS.md)

**Evidence.** Sequence trace, business IDs, and a reconciliation or operator decision.

**Critical check.** No duplicated booking and gaps trigger recovery.

**Six scoring criteria.** Protocol sequence, Business identifiers, Reconnect, Risk boundary, Reconciliation, Operator communication.

## SQL messaging

**PostgreSQL and messaging correctness** · [Day 26](day-26/README.md) H3 · 50 minutes

Use [the SQL fixture](../infrastructure/docker/postgres/senior_lab.sql) against a disposable PostgreSQL instance. Query the latest three trades per instrument with display name, breaking ties on event ID. Separately select 25 recent EUR/USD rows and compare `EXPLAIN (ANALYZE, BUFFERS)` before and after an index you justify.

From the repository root in WSL, prepare the lab during Day 26 H1:

```bash
docker compose -f infrastructure/docker/compose.yaml --profile db up -d db
docker compose -f infrastructure/docker/compose.yaml --profile db exec -T db psql \
  -U tradinglab -d tradinglab -v ON_ERROR_STOP=1 < infrastructure/docker/postgres/senior_lab.sql
```

Send the script again only if setup was interrupted. In two separate terminals, open `docker compose -f infrastructure/docker/compose.yaml --profile db exec db psql -U tradinglab -d tradinglab` and use fresh synthetic event and instrument identifiers. The course's Compose profile loads the projection function when it initialises its lab database.

In two transactions, apply the same synthetic event ID through the [projection function](../infrastructure/docker/postgres/schema.sql). Hold the first open briefly, start the second on another connection, commit the first and record both results and the final delta. Try a changed payload. Explain a crash after database commit but before the consumer records its offset. Place the producer outbox and consumer dedup in their own boundaries. If PostgreSQL is unavailable, record a partial attempt and the intended assertions. [PostgreSQL isolation](https://www.postgresql.org/docs/17/transaction-iso.html) · [Query plans](https://www.postgresql.org/docs/17/using-explain.html)

**Evidence.** SQL result and plans, a two-session outcome, and a commit/offset timeline.

**Critical check.** Demonstrate one database effect despite two submissions and justify offset handling.

**Six scoring criteria.** Data model, Query correctness, Plan interpretation, Isolation and locking, Retry/outbox reasoning, Observed evidence.

## Java service

**Core Java and Spring service fluency** · [Day 28](day-28/README.md) H2 · 25 minutes

Model a Spring request handler with one deadline and a slow dependency. Draw executor and connection-pool use, injected service, transaction boundary, where a duplicate can safely acknowledge, and failure/rejection paths. Explain ownership of immutable inputs, interruption, and one issue with a transactional method invoked through the same object. Demonstrate slow-subscriber and duplicate/timeout checks on the learner boundary. State who terminates TLS and justify a cache or no-cache decision. [Spring and HTTP lab](../docs/runbooks/INTEGRATIONS.md#spring-and-http)

**Evidence.** Deadline/pool diagram, failure and duplicate acceptance cases, and one transaction boundary.

**Critical check.** Timeout and retry policy keeps resource use bounded and prevents repeated effects.

**Six scoring criteria.** Java data model, Spring wiring and boundary, Deadline/pool reasoning, Idempotency, Failure tests, Trade-off.

## Storage HLD

**Backup and restore system design** · [Day 32](day-32/README.md) H3 · 45 minutes

Ten tenants each generate 2 TiB logical data/day, with 20% unique changes and 30-day retention. Target restore of 1 TiB within four hours. Estimate storage and restore bandwidth. Draw snapshot, manifest, chunk ownership, verification, immutability/retention, quotas, audit and recovery. After 25 minutes remove a metadata replica or its leader. Describe effect on restore and writes, recovery point, and one cost decision.

**Evidence.** Whiteboard, capacity and cost estimate, RPO/RTO, and one changed requirement.

**Critical check.** Restore does not expose corrupt or unauthorised data.

**Six scoring criteria.** Requirements and sizing, Write and restore paths, Metadata consistency, Recovery, Isolation and cost, Changed requirement.

## Production incident

**Production incident and communication** · [Day 33](day-33/README.md) H4 · 45 minutes

A release doubles p99 and queue depth. CPU is flat, some workers are blocked and consumer offsets advance. Use the Day 33 metrics and Day 16 JVM data. State user impact, two competing hypotheses, discriminating signals, a bounded mitigation, and a user-facing recovery check. Use an owned local delay or the synthetic scenario, and label the evidence. Give an operator a 60-second update and assign one preventive follow-up. [Measurement lab](../docs/benchmarks/MEASURE.md)

**Evidence.** Impact, two hypotheses, evidence, a mitigation and recovery check, and a short update.

**Critical check.** Mitigation is bounded and the recovery signal measures user impact.

**Six scoring criteria.** Impact and triage, Hypotheses, Evidence and falsification, Mitigation, Recovery check, Communication and follow-up.

## Release rollback

**Controlled rollout and rollback** · [Day 37](day-37/README.md) H2 · 30 minutes

Use the lab rollout with a backward-compatible configuration or API change. Pick a numeric abort trigger and a ready signal before release. Record the deployed version, unsuccessful readiness or change check, regression and rollback verification. Explain compatibility during deployment and how you avoid undoing non-reversible data changes. If kind is unavailable, run the local probe or manifest simulation and identify the runtime assertion still open. [Rollout runbook](../docs/runbooks/PLATFORM.md#stateless-rollout-and-rollback)

**Evidence.** Rollout plan, health evidence, abort trigger, rollback or local simulation trace.

**Critical check.** Rollback preserves compatibility and a verified endpoint or state.

**Six scoring criteria.** Deployment scope, Compatibility, Readiness check, Stop criterion, Rollback verification, Change communication.

## Security review

**Authorization and trust-boundary review** · [Day 39](day-39/README.md) H4 · 30 minutes

Use two fictional tenants and a trusted caller claim. Specify read authorisation, including object ownership and permission. The lab's trusted claim is an input from an assumed authentication boundary. Run the [authorization suite](../curriculum/src/test/java/org/tradinglab/operations/SeniorTenantAccessExerciseTest.java) with `.\mvnw.cmd -q -Pexercises -Dtest=SeniorTenantAccessExerciseTest test` or `./mvnw`. Demonstrate same-tenant read allow, other-tenant deny, missing role deny and mutation deny. Sketch a redacted audit event, least privilege and where credentials are handled.

**Evidence.** Trust-boundary sketch, permission tests, redacted audit sample, and runbook update.

**Critical check.** Cross-tenant access is denied and tools cannot mutate data.

**Six scoring criteria.** Trust boundaries, Authentication and identity, Object-level access, Negative tests, Audit and secrets, Least privilege.

## Tech lead

**Technical leadership and alignment** · [Day 40](day-40/README.md) H4 · 25 minutes

Engineering wants to ship a faster quote path. Operations needs a reversible rollout and support wants migration notice. Write a one-page decision, requirements, options, decision owner, delegated milestones, reviews, success and abort criteria. Role-play disagreement and a coaching conversation. The **People manager** variant uses the same clock for delegation and staffing, hiring calibration and a supportive but specific performance-feedback conversation.

**Evidence.** Decision memo, milestones, ownership, conflict conversation, and a follow-up date.

**Critical check.** A named decision owner and explicit quality/abort criteria are present.

**Six scoring criteria.** Problem framing, Stakeholder alignment, Delegation, Trade-off, Quality and escalation, Mentoring or feedback.

## AI engineering

**AI-assisted engineering judgement** · [Day 40](day-40/README.md) H4 · 20 minutes

Use three known synthetic cases and one missing-evidence case from the [agent runbook](../docs/runbooks/AGENT.md). Compare the deterministic baseline with a local model or a deliberately flawed written answer. Mark unsupported claims and false diagnoses, and show how proposed actions stay read-only or go through human review. Record cases, outcomes and one fix.

**Evidence.** Small evaluation table, one unsafe/unsupported response handling case, and verification notes.

**Critical check.** Generated recommendations stay read-only and unsupported claims are identified.

**Six scoring criteria.** Evaluation set, Evidence alignment, Failure handling, Permission boundary, Human verification, Decision record.

## Portfolio handoff

**Capstone take-home and handoff** · [Day 41](day-41/README.md) H2 · 25 minutes

Take one learner-authored change and write a reproducible handoff with requirements, scoped diff, tests, observed output and trade-offs. Review it as a take-home. The **Full-stack handoff** variant uses the same 25 minutes for a small Angular quote-status widget. Cover loading, stale, empty, reconnect and error states, document a keyboard-accessible flow, and describe a frontend/API contract test and a browser performance check. A paper prototype is fine and should be labelled accordingly.

**Evidence.** Small diff, README section, verification output, and concise handoff.

**Critical check.** The reviewer can reproduce the claimed result using synthetic data.

**Six scoring criteria.** Requirements, Scope and design, Diff quality, Reproducibility, Trade-offs, Handoff.

## Systems Java

**Systems coding I — concurrency** · [Day 42](day-42/README.md) H1 · 45 minutes

Option A adds a blocked submitter and a close-and-drain contract to a bounded queue. Option B adds failure propagation and cancelled descendants to a DAG scheduler. Clarify accepted work, interrupt handling, ordering and who owns transitions. Reproduce a race with a bounded test and explain complexity and shutdown. Choose the variation before opening any past implementation.

**Evidence.** Candidate code, a race or cancellation test, and an ownership explanation.

**Critical check.** No lost accepted work, deadlock or unbounded wait under the stated contract.

**Six scoring criteria.** API contract, State ownership, Concurrency correctness, Cancellation and shutdown, Tests, Bounds and trade-off.

## Systems storage

**Systems coding II — storage** · [Day 42](day-42/README.md) H2 · 45 minutes

Vary positional file copy so the existing output survives an empty, short or failing source and an interrupted worker. Define offset advancement, channel ownership, cancellation and atomic publish. Alternate with a versioned map with pinned readers and a stated retention bound. Demonstrate one failure and resource cleanup.

**Evidence.** Candidate code, failure and cleanup tests, and a byte/offset trace.

**Critical check.** Partial or corrupt output is never published as complete.

**Six scoring criteria.** Contract, Offset and short I/O, Concurrency/limits, Failure and cleanup, Tests, Complexity.

## FX HLD

**Bank FX pricing and execution system design** · [Day 43](day-43/README.md) H1 · 45 minutes

Design an OTC EUR/USD system at 100 RFQs/s with two synthetic liquidity venues and a bounded hedge path. Cover a stale venue, executable depth, credit and pre-trade controls, quote expiry, concurrent retries, one trade booking, and a partial hedge or failed reconciliation. At minute 25 double offered load and withdraw a venue. Set a latency budget, prove the signed exposure and show what must replay.

**Evidence.** Whiteboard, p99 assumptions, state boundaries, and an RFQ recovery trace.

**Critical check.** One client acceptance has at most one booking and residual hedge risk remains visible.

**Six scoring criteria.** Requirements and sizing, Pricing and market data, Quote and credit gates, Booking/dedup, Hedge and reconciliation, Latency and recovery.

## General HLD

**Unfamiliar backend system design** · [Day 43](day-43/README.md) H2 · 45 minutes

Design multi-tenant bulk report status at 500 reads/s, 50 submissions/s and 30 days of history. Cover requirements, API and dedup, indexes/partitioning, queue ownership, tenant quotas, consistency, cost and operational rollout. An older region sends a delayed completion after failover. Explain isolation, ownership and what can be stale.

**Evidence.** Whiteboard, sizing, API and storage choices, and failure/rollout notes.

**Critical check.** No cross-tenant visibility or unbounded work on dependency failure.

**Six scoring criteria.** Requirements and sizing, APIs and data model, Boundaries and scale, Consistency, Failure and security, Cost and rollout.

## Behavioural

**Hiring-manager and behavioural loop** · [Day 44](day-44/README.md) H2 · 45 minutes

Use six private stories and two actual projects. Cover ownership, technical trade-off, incident, conflict, mentoring and ambiguity. The interviewer challenges alternatives, scope and what the candidate can substantiate. Explain team contributions and your own actions. Finish with role fit, recruiter follow-up and one missed answer. [Hiring-manager template](../docs/interviews/HIRING_MANAGER.md)

**Evidence.** Scored mock with two deep dives, defensible outcomes, and one follow-up to refine.

**Critical check.** Evidence and ownership are accurate and disclosable.

**Six scoring criteria.** Scope and ownership, Technical judgement, Outcome evidence, Influence or conflict, Mentoring and failure, Reflection and clarity.

## Integrated final

**Integrated senior oral and failure defence** · [Day 45](day-45/README.md) H1 · 45 minutes

Walk through market data, quoting, trade booking, hedge, forced journal and verified restore. Explain what can time out after success. Vary pricing freshness, overload, stale writer epoch or restore integrity while defending a non-negotiable invariant. Label measured, simulated and hypothesised evidence. In H2 run the capstone and choose one scored retry for the target role.

**Evidence.** Architecture defence, failure trace, score, and one explicit next practice action.

**Critical check.** The explanation preserves data and risk invariants and distinguishes measured results from assumptions.

**Six scoring criteria.** Architecture, Input and data invariants, Concurrency, Failure and recovery, Performance evidence, Communication.
