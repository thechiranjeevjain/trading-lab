# Day 36 — Wed 20 Jan 2027 — Kubernetes (2h)

[Day 35](../day-35/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 37](../day-37/README.md)

## Objectives and prerequisite recap

Use a local Docker daemon and one named kind cluster. Read Kubernetes probes and PVC basics.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Kubernetes can restart a sick container and hold back traffic while it recovers.

Liveness tests whether restart may help. Readiness gates traffic. Startup protects slow initialization from premature liveness restarts. A local state volume and a Recreate rollout keep one writer.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Create single-node kind cluster; learn Pod/Deployment/Service/probes/requests/limits | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Named kind context, YAML and probe outputs |
| H2 | 08:00–09:00 | Deploy app; kill pod and verify restart and durable state; explain StatefulSet; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Pod deletion, new readiness and retained boot counter |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/PLATFORM.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-36). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Packaging, process readiness and release evidence](../../docs/learning/PLATFORM.md#from-laptop-to-ready-service). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day36ExerciseTest](../../curriculum/src/test/java/org/tradinglab/platform/Day36ExerciseTest.java) before editing [Probes.java](../../infrastructure/kubernetes/src/main/java/org/tradinglab/platform/Probes.java) (`org.tradinglab.platform.Probes`).
2. **Contract.** Implement Probes.status and run a lab Pod deletion. Inspect retained boot state and readiness before sending traffic.
3. **Example.** A healthy owner while replaying is live and unready. A dead owner is neither.
4. **Hint ladder.** Sketch a liveness/readiness truth table before YAML changes.
5. **Common trap.** Using a remote dependency check as liveness can cause restart storms.
6. **Stretch.** Compare Deployment + PVC to StatefulSet identity and scheduling semantics.

```bash
./mvnw -q -Pexercises -Dtest=Day36ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day36ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Apply the lab manifest to the named kind context. Inspect logs, readiness and restart evidence.

## DSA and viva

**DSA (20 min in H2).** Flood fill regions in a grid.

**Pattern and evidence.** BFS/DFS with explicit visited marking.

1. When does a readiness failure matter? Follow-up: keepalive clients.
2. Why not two shared-volume writers? Follow-up: access modes.
3. What are requests vs limits? Follow-up: CPU throttling.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Have the architect state Deployment/Service boundaries. Verify the agent's proposed probe and rollout only in the local lab.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-36): complete kubernetes 2h`.
