# Day 37 — Thu 21 Jan 2027 — K8s deployment & CI (2h)

[Day 36](../day-36/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 38](../day-38/README.md)

## Objectives and prerequisite recap

Recap probes, immutable build inputs and safe lab context selection.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A release waits for healthy replacement instances. If a change fails, inspect why and roll back.

CI checks baseline and separate reference. Deployment uses a single-writer persistent example plus a separate stateless rolling example. Kubernetes records rollout progress; operator decides rollback from evidence.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Practice rolling update, config/secrets, rollback; write CI build/test/image workflow | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Rendered rollout manifests, CI run or equivalent local check |
| H2 | 08:00–09:00 | Controlled rollout, failed readiness and rollback | 00–05 prepare owned lab · 05–35 controlled rollout and rollback round · 35–50 deployment DSA or recruiter prep · 50–55 record evidence · 55–60 break | Readiness failure and rollback evidence with environment and abort criteria |

## Senior interview rounds

- H2 · 30 min · [Controlled rollout and rollback](../SENIOR_ROUNDS.md#release-rollback)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/PLATFORM.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-37). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Packaging, process readiness and release evidence](../../docs/learning/PLATFORM.md#from-laptop-to-ready-service). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day37ExerciseTest](../../curriculum/src/test/java/org/tradinglab/platform/Day37ExerciseTest.java) before editing [Rollout.java](../../infrastructure/kubernetes/src/main/java/org/tradinglab/platform/Rollout.java) (`org.tradinglab.platform.Rollout`).
2. **Contract.** Implement Rollout.assess. Render the Helm recipe and use the stateless Deployment to observe failure and rollback. Keep the workflow read-only.
3. **Example.** Two new ready replicas and Pending=false completes. A deadline with one ready calls for rollback.
4. **Hint ladder.** Draw revision state and intended replica count. Identify how failed readiness appears.
5. **Common trap.** Rolling two writers onto one state directory permits overlapping mutation.
6. **Stretch.** Add an immutable image digest and record manifest/image revision correlation.

```bash
./mvnw -q -Pexercises -Dtest=Day37ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day37ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Render the Helm values and use the disposable kind namespace to observe a readiness failure and undo a deployment.

## DSA and viva

**DSA (20 min in H2).** Schedule tasks with cooldown.

**Pattern and evidence.** Frequency counts and heap or idle-slot reasoning.

1. Readiness or deadline? Follow-up: diagnose with events.
2. Secret versus config map? Follow-up: encryption at rest and RBAC.
3. Rollback limitations? Follow-up: data/schema compatibility.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Review a staged CI or manifest change, then list the exact local gate and the external mutation that needs fresh human authorization.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-37): complete k8s deployment  ci 2h`.
