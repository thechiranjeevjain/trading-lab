# Day 38 — Fri 22 Jan 2027 — AWS and IaC (2h)

[Day 37](../day-37/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 39](../day-39/README.md)

## Objectives and prerequisite recap

Read OpenTofu and the operator checklist. Mock AWS APIs before reviewing a real plan.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A blueprint anticipates infrastructure and lets you inspect changes before applying them.

The mock proves API behavior. Real AWS identity, policy, network and billing each require independent checks. Default OpenTofu variables create zero resources and storage/public access controls are explicit.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Write OpenTofu plan for minimal VPC/IAM/ECR/S3 and EC2/EKS alternatives; cost preview | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Mocked plan/validation and cost comparison |
| H2 | 08:00–09:00 | Test AWS API integration locally with Moto; no credentials/paid provisioning by default; document deploy/destroy steps | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Loopback Moto hash and named cleanup checklist |

## Ten-minute reading

Start with [the lab notes](../../infrastructure/aws/README.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-38). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Packaging, process readiness and release evidence](../../docs/learning/PLATFORM.md#from-laptop-to-ready-service). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day38ExerciseTest](../../curriculum/src/test/java/org/tradinglab/platform/Day38ExerciseTest.java) before editing [CloudGuard.java](../../infrastructure/aws/src/main/java/org/tradinglab/platform/CloudGuard.java) (`org.tradinglab.platform.CloudGuard`).
2. **Contract.** Implement CloudGuard.mockEndpoint and approved. Run the loopback-only Moto recipe; review VPC, IAM, storage, ECR and compute alternatives.
3. **Example.** http://127.0.0.1:5000 passes. Lookalike hosts and plans outside the named allowlist fail.
4. **Hint ladder.** Separate endpoint parsing from approval. Inspect which API commands would authenticate even in a plan.
5. **Common trap.** A mock success says nothing about actual IAM policy enforcement.
6. **Stretch.** Estimate EC2 versus EKS including ECR, logs, volumes and data transfer.

```bash
./mvnw -q -Pexercises -Dtest=Day38ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day38ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the Moto round trip at loopback and validate the OpenTofu configuration without a backend. Real cloud commands require separate authorization.

## DSA and viva

**DSA (20 min in H2).** Merge overlapping intervals.

**Pattern and evidence.** Sort and sweep. Explain closed versus half-open ranges.

1. What makes IAM least privilege? Follow-up: restrict bucket prefix and principal.
2. Why no NAT in the minimal VPC? Follow-up: private egress.
3. How do you validate cleanup? Follow-up: recent charges and retained data.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Explain one IAM, network or IaC plan boundary unaided. Let the reviewer suggest a check using synthetic inputs or the mock service.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-38): complete aws and iac 2h`.
