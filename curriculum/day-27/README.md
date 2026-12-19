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
| H1 | 06:30–07:30 | Run Aeron IPC with a stalled subscriber and implement a bounded offer retry | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | BACK_PRESSURED and ordered receipt after the subscriber drains |
| H2 | 20:45–21:45 | Compare handoffs and write a design trade-off story | 00–12 JMH comparison · 12–30 DSA · 30–45 write trade-off story · 45–55 viva and commit · 55–60 break | Comparable result or blocker plus a private design decision and alternative |

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/benchmarks/MEASURE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-27). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Framing, sequence, offsets and effects](../../docs/learning/MESSAGING.md#bytes-messages-and-effects). Use it inside the existing reading or viva block.

## Assignment and acceptance

The scheduled H1 practical uses [Aeron IPC](#scheduled-aeron-ipc). The handoff exercise below is an alternate H1 practical.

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

## Scheduled Aeron IPC

Use H1 for Aeron IPC and H2 for the existing comparison and design write-up. The Disruptor experiment is an alternate H1 practical. Keep the H2 DSA timebox.

Keep your bounded offer implementation for the [Day 28 request and reply streams](../day-28/README.md#scheduled-aeron-gap-and-order-retry).

1. Read [the tests](../src/aeron-test/java/org/tradinglab/connectivity/AeronIpcExerciseTest.java) and [the IPC notes](../../docs/runbooks/NATIVE_CONNECTIVITY.md#aeron-ipc). Use a temporary driver directory and a finite attempt budget.
2. Complete the offer policy in [AeronOffer.java](../../connectivity/messaging/src/aeron/java/org/tradinglab/connectivity/AeronOffer.java). A successful append ends the retry loop. Decide what to do for recoverable status, terminal status and interruption.
3. Verify that the slow receiver forces `BACK_PRESSURED`. Let it poll and verify that all accepted fragment IDs, including the retried fragment, arrive once in order. Explain what an offer result tells the sender about receiver-side work.

```powershell
.\mvnw.cmd -q '-Paeron-ipc,exercises' -Dtest=AeronIpcExerciseTest test
```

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

## AI engineering practice

**H1 · Learning mode.** Sketch framing and flow control before reviewing a proposed TCP/UDP failure trace. Reproduce the issue on loopback.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-27): complete lowlatency transport 2h`.
