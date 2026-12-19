# Day 33 — Sun 17 Jan 2027 — System design & observability (4h)

[Day 32](../day-32/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 34](../day-34/README.md)

## Objectives and prerequisite recap

Bring one incident trace and draw the teaching on-path and off-path boundaries.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A dashboard reports what the system observed. A person still needs to interpret the signals.

Define metrics for rates, queue depth, lag, latency distributions and GC alongside actionable SLOs. Use finite label sets. Align symptom timing with queue or journal events to test hypotheses.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Draw bank–venue–journal–bus architecture and failure boundaries | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Bank/venue architecture and failure-boundary diagram |
| H2 | 08:30–09:30 | Define SLOs, metrics (queue lag, P99, throughput, GC), logs, traces and alerts | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | SLO definition and metric names/units |
| H3 | 09:30–10:30 | Instrument app and create minimal Prometheus/Grafana configuration or local metrics view | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Scrape/readiness output and dashboard observation |
| H4 | 10:30–11:30 | Production incident diagnosis, mitigation and communication | 00–05 open incident · 05–50 incident response and recovery round · 50–55 checkpoint score and postmortem · 55–60 break | Impact, rival hypotheses, measured or simulated mitigation, recovery check and update |

## Senior interview rounds

- H4 · 45 min · [Production incident and communication](../SENIOR_ROUNDS.md#production-incident)

Record evidence in the dashboard or [progress tracker](../PROGRESS.md).

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/PLATFORM.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-33). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Metrics, logs, traces and diagnostic evidence](../../docs/learning/PLATFORM.md#observability-and-cloud-boundaries). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day33ExerciseTest](../../curriculum/src/test/java/org/tradinglab/application/Day33ExerciseTest.java) before editing [ServiceMetrics.java](../../infrastructure/monitoring/src/main/java/org/tradinglab/application/ServiceMetrics.java) (`org.tradinglab.application.ServiceMetrics`).
2. **Contract.** Implement ServiceMetrics.encode for consistent Prometheus unit names and low cardinality. Run the optional scrape and design an SLO.
3. **Example.** 5000000 ns becomes 0.005 seconds. Rejected cannot exceed offered.
4. **Hint ladder.** Classify counters vs gauges. Sketch request size, percentiles and error budget scope before composing a dashboard.
5. **Common trap.** A rolling average can conceal a tail spike. A sampled maximum is distinct from P99.
6. **Stretch.** Add an SLO histogram with bucket boundaries justified by sample data.

```bash
./mvnw -q -Pexercises -Dtest=Day33ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day33ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Expose /metrics, inspect scrape output, and record a dashboard hypothesis before injecting a local scenario.

## DSA and viva

**DSA (30 min in H2).** Subarray sum equals k.

**Pattern and evidence.** Prefix sums and a frequency map with zero prefix.

1. What should alert? Follow-up: symptoms versus causes.
2. How avoid high-cardinality labels? Follow-up: trace IDs.
3. Logs vs traces? Follow-up: asynchronous handoff.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Give the reviewer only the task, one metric, one trace and the baseline. Require a competing hypothesis with a next measurement.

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

Suggested commit message `lab(day-33): complete system design  observability 4h`.
