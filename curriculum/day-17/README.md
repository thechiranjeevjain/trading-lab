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
| H1 | 07:00–08:00 | Benchmark ITCH decoding before and after removing the payload copy | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Copying baseline JSON, workload and JVM settings |
| H2 | 08:00–09:00 | Compare ITCH p50, p99, throughput and bytes per operation | 00–10 tests · 10–30 DSA · 30–45 compare sample and allocation data · 45–55 viva/commit · 55–60 break | Matched JMH runs and one limit of the comparison |

## Ten-minute reading

Start with [the lab notes](../../docs/benchmarks/MEASURE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-17). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Queueing, measurement boundaries and tail latency](../../docs/learning/JVM.md#queueing-and-latency). Use it inside the existing reading or viva block.

## Assignment and acceptance

The scheduled work uses the [ITCH decoder comparison](#scheduled-itch-decoder-comparison). The handoff exercise below is an alternate use of the practical and measurement blocks.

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

## Scheduled ITCH decoder comparison

Use the H1 practical block and H2 measurement block for this lab. The handoff experiment above is an alternate workload for those blocks.

1. Read [the decoder tests](../src/test/java/org/tradinglab/connectivity/ItchDecodeExerciseTest.java). Run the copying baseline using [the benchmark recipe](../../docs/runbooks/NATIVE_CONNECTIVITY.md#measure-before-and-after). Save its raw JSON outside the build folder.
2. Complete `direct` in [ItchAddFields.java](../../connectivity/messaging/src/main/java/org/tradinglab/connectivity/ItchAddFields.java). Start with the offset table used by the copying baseline and verify unaligned, unsigned and malformed input.
3. Run both variants with the same settings. Report p50, p99, ops/s and B/op. Explain what conclusion you would withhold if p99 moved by a few nanoseconds but B/op dropped sharply.

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=ItchDecodeExerciseTest test
```

## DSA and viva

**DSA (20 min in H2).** Kth largest in a stream.

**Pattern and evidence.** Fixed-size heap. Explain when order-statistic structures help.

1. Why forks? Follow-up: JIT state and benchmark ordering.
2. How do coordinated omission and saturation change P99? Follow-up: load generator.
3. Compare throughput and latency mode. Follow-up: queue transfer.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Freeze JMH inputs and ask the reviewer to spot warmup, allocation or p99 mistakes. Add one evaluation case that catches a bad claim.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-17): complete benchmarking 2h`.
