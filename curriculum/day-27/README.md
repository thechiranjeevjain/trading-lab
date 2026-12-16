# Day 27 — Mon 11 Jan 2027 — Low-latency transport (2h)

[Day 26](../day-26/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 28](../day-28/README.md)

## Objectives and prerequisite recap

Use Day 14 handoff and Day 17 measurement. Start with a same-JVM Disruptor experiment.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A fast in-memory handoff takes a different path than a durable background courier.

Compare queue and Disruptor under equal message contents, same staging and an explicit wait strategy. Loopback is a separate scenario. Record measurement coverage and any coordinated omission.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Learn why Aeron/Disruptor differs from Kafka; run scoped transport or library experiment | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Pinned Disruptor experiment command and equal-work definition |
| H2 | 20:45–21:45 | Compare handoffs and write a design trade-off story | 00–12 JMH comparison · 12–30 DSA · 30–45 write trade-off story · 45–55 viva and commit · 55–60 break | Comparable result or blocker plus a private design decision and alternative |

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/benchmarks/MEASURE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-27). Write down the failure or invariant the reading helped clarify.

## Assignment and acceptance

1. Read [Day27ExerciseTest](../../curriculum/src/test/java/org/tradinglab/connectivity/Day27ExerciseTest.java) before editing [TransportSample.java](../../connectivity/messaging/src/main/java/org/tradinglab/connectivity/TransportSample.java) (`org.tradinglab.connectivity.TransportSample`).
2. **Contract.** Implement TransportSample.latencies. Enforce unique event IDs and nonnegative elapsed durations using one monotonic clock.
3. **Example.** Sent at 20ns and seen at 24ns yields 4ns in the synthetic fixture, not a measured run.
4. **Hint ladder.** Correlate IDs before deriving durations. Confirm clock domains and define workload.
5. **Common trap.** Comparing publish return with consumer receipt mixes completion points.
6. **Stretch.** Compare local sockets against a fixed-size serializer under a separate equal-work experiment.

```bash
./mvnw -q -Pexercises -Dtest=Day27ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day27ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Run the Disruptor experiment with the supplied JMH recipe. Label the comparison as in-process handoff and leave cross-process throughput as a separate stretch.

## DSA and viva

**DSA (20 min in H2).** Median from a data stream.

**Pattern and evidence.** Two heaps. Demonstrate floating conversion before overflow.

1. How does Disruptor use sequences? Follow-up: wait strategy CPU.
2. When is Kafka appropriate? Follow-up: replay or fanout.
3. What makes timing fair? Follow-up: tail censoring.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## Existing Java exercises

Use the existing H2 DSA slot for running median and its review.

<details>
<summary>Review after your attempt</summary>

- [Median from a data stream](../../../TechStudyNotes/Codes/DSA10days/src/main/java/org/chijai/day7/session1/heap/Median.java#L42)

</details>

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-27): complete lowlatency transport 2h`.
