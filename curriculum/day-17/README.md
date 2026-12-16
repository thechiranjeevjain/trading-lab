# Day 17 — Fri 01 Jan 2027 — Benchmarking (2h)

[Day 16](../day-16/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 18](../day-18/README.md)

## Objectives and prerequisite recap

Recap checked time units, baseline queue workloads and JVM warmup.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

Run the same race more than once after warming up, and check whether you counted the same work.

Use separate forks, modes, sample sizes and identical work definitions. A microbenchmark is evidence about the harness and environment; capture outliers and rate denominators.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Add JMH comparison of synchronized, queue and ring baseline; warmup and forks | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | JMH configuration and warmup/fork choices |
| H2 | 08:00–09:00 | Record throughput and latency percentiles with honest methodology; identify bottleneck; review concurrency | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Sample JSON and one fair workload comparison or a documented tool blocker |

## Ten-minute reading

Start with [the lab notes](../../docs/benchmarks/MEASURE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-17). Write down the failure or invariant the reading helped clarify.

## Assignment and acceptance

1. Read [Day17ExerciseTest](../../curriculum/src/test/java/org/tradinglab/benchmarks/Day17ExerciseTest.java) before editing [Measurements.java](../../benchmarks/src/main/java/org/tradinglab/benchmarks/Measurements.java) (`org.tradinglab.benchmarks.Measurements`).
2. **Contract.** Implement Measurements.percentile with nearest rank, ordered copy and range checks, plus per-second rate. Run JMH and record your actual settings.
3. **Example.** For [9,1,5,2,100], p50=5 and p99=100; 1000 completions in 2 seconds is 500/s.
4. **Hint ladder.** Start by defining sample and quantile convention, then test one-element and no-sample cases.
5. **Common trap.** A producer-only loop may benchmark rejection instead of handoff.
6. **Stretch.** Measure allocation with JMH gc profiler when available.

```bash
./mvnw -q -Pexercises -Dtest=Day17ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day17ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the optional JMH module. Keep raw results and compare same-unit measurements from the same machine.

## DSA and viva

**DSA (20 min in H2).** Kth largest in a stream.

**Pattern and evidence.** Fixed-size heap. Explain when order-statistic structures help.

1. Why forks? Follow-up: JIT state and benchmark ordering.
2. How do coordinated omission and saturation change P99? Follow-up: load generator.
3. Compare throughput and latency mode. Follow-up: queue transfer.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-17): complete benchmarking 2h`.
