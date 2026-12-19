# TradingLab syllabus and prerequisite order

**45 lessons · 114 hours · 16 December 2026 to 29 January 2027 · Asia/Kolkata.** The [semester timetable](SEMESTER.md) breaks each lesson into hourly activities, minute marks and evidence. The [calendar file](calendar.ics) has the same 114 study blocks. The dates in this syllabus are planned slots. Record actual work in the [progress tracker](PROGRESS.md).

## How to follow the prerequisites

Each row names the earlier lessons whose concepts or evidence you should be able to reuse. An arrow means “learn or demonstrate this before using it here.” This is a learning graph. A prerequisite may teach a technique even when the later exercise provides its own scaffolding.

Think of each day as a brick. You can build the order-book branch and the FX quote branch separately after Day 01. You need both the durability and messaging bricks before you can prove that an order survives a crash and a retry. A **topological sort** puts every prerequisite earlier than its dependent. The scheduled order **Day 01 through Day 45** satisfies the graph. It gives one path through the material while keeping the 2-hour weekday and 4-hour weekend sessions.

At the end of a lesson, close the reference and produce the evidence in the rightmost column. If a downstream lab stalls on an earlier concept, reopen that day's brief and reproduce its smallest test or trace. Then return to the dependent lab. Use the [reading map](../docs/READINGS.md) for targeted references and keep timed attempts closed-book.

## How the branches join

This diagram shows the main joins. The daily tables list the full set of prerequisites.

```mermaid
flowchart TD
    D01["01 Java and units"] --> D02["02 Order book"]
    D02 --> D03["03 Matching"]
    D03 --> D04["04 Lifecycle"]
    D04 --> D05["05 Risk and settlement"]
    D01 --> D06["06 FX quotes"]
    D06 --> D07["07 Pricing"]
    D07 --> D08["08 RFQ"]
    D08 --> D09["09 Booking and P&L"]
    D09 --> D10["10 Hedging"]
    D10 --> D43["43 Cold design rounds"]

    D01 --> D11["11 Queue and pool"]
    D03 --> D13["13 Single writer"]
    D11 --> D13
    D11 --> D12["12 DAG scheduler"]
    D13 --> D18["18 Journal"]
    D18 --> D19["19 Snapshots"]
    D19 --> D22["22 Verified restore"]
    D12 --> D23["23 Scheduled backup"]
    D22 --> D23

    D05 --> D24["24 Maven runtime and consumer"]
    D24 --> D26["26 Kafka replay and durable inbox"]
    D18 --> D26
    D24 --> D25["25 FIX and OUCH"]
    D06 --> D28["28 ITCH gap and OUCH retry"]
    D25 --> D28
    D27["27 Aeron backpressure"] --> D28
    D18 --> D29["29 Replica replay"]
    D29 --> D30["30 Fencing"]
    D05 --> D41["41 Integrated crash and replay"]
    D26 --> D41
    D28 --> D41
    D30 --> D41
    D41 --> D44["44 Project deep dive"]
    D12 --> D42["42 Cold system coding"]
    D42 --> D45["45 Oral exam and demo"]
    D43 --> D45
    D44 --> D45
```

```mermaid
flowchart LR
    D24["24 Runnable application"] --> D34["34 Docker packaging"]
    D26["26 Kafka and database boundary"] --> D35["35 Compose profiles"]
    D34 --> D35
    D31["31 Linux and TCP"] --> D36["36 Kubernetes probes"]
    D34 --> D36
    D36 --> D37["37 Rollout and CI"]
    D36 --> D38["38 Local IaC and cloud model"]
    D32["32 Failure and recovery"] --> D33["33 SLO and incident signals"]
    D33 --> D39["39 Read-only diagnostics"]
    D38 --> D39
    D39 --> D40["40 Evidence-based AI workflow"]
    D37 --> D45["45 Oral exam and demo"]
    D40 --> D45
```

## Exchange and bank FX

**Days 01–10 · 24 hours.** Build a venue that can match and settle orders, then a bank that can price, book and hedge synthetic FX.

| Day | Planned date | Study window (IST) | Hours | Prerequisites | Syllabus | Show from memory or in the lab |
| --- | --- | --- | --- | --- | --- | --- |
| [01](day-01/README.md) | Wed 16 Dec 2026 | 07:00–09:00 | 2 h | — | **Environment & baseline.** Set up Java 21 and Maven; model Order and Trade with explicit units. | Wrapper smoke result and an invalid-order test. |
| [02](day-02/README.md) | Thu 17 Dec 2026 | 07:00–09:00 | 2 h | 01 | **Order book.** Build ordered price levels with FIFO queues. | Best bid and ask, empty book and same-price FIFO. |
| [03](day-03/README.md) | Fri 18 Dec 2026 | 07:00–09:00 | 2 h | 02 | **Matching.** Match compatible prices and emit fills at the resting price. | Crossing, partial and non-crossing traces. |
| [04](day-04/README.md) | Sat 19 Dec 2026 | 07:30–11:30 | 4 h | 03 | **Order lifecycle.** Cancel by order ID, preserve quantity and generate repeatable scenarios. | Duplicate or partial-cancel trace and recorded seed. |
| [05](day-05/README.md) | Sun 20 Dec 2026 | 07:30–11:30 | 4 h | 04 | **Pre-trade risk.** Reserve funds and positions; release or settle them through the order lifecycle. | Cash, position and reservation reconciliation with price improvement. |
| [06](day-06/README.md) | Mon 21 Dec 2026 | 06:30–07:30 and 20:45–21:45 | 2 h | 01 | **FX market data.** Normalize FX quotes with bid, ask, freshness and sequence. | Stale, crossed and valid quote cases at a time boundary. |
| [07](day-07/README.md) | Tue 22 Dec 2026 | 06:30–07:30 and 20:45–21:45 | 2 h | 06 | **Pricing engine.** Calculate mid, spread, tick rounding and inventory skew. | Hand calculation checked against both sides of an executable quote. |
| [08](day-08/README.md) | Wed 23 Dec 2026 | 07:00–09:00 | 2 h | 07 | **RFQ and streams.** Build RFQ and streaming quote state transitions. | Expiry, wrong-client and duplicate-acceptance checks. |
| [09](day-09/README.md) | Thu 24 Dec 2026 | 07:00–09:00 | 2 h | 08 | **Bank execution and P&L.** Record client fills, positions, cost basis and P&L. | Signed base-position and quote-cash reconciliation. |
| [10](day-10/README.md) | Fri 25 Dec 2026 | 07:00–09:00 | 2 h | 09 | **Hedging and routing.** Choose a fresh hedge venue, cap the hedge and handle residual exposure. | RFQ-to-hedge trace including partial fill or no eligible venue. |

## Java concurrency and latency

**Days 11–17 · 18 hours.** Build bounded handoffs, assign state ownership and measure what changes on a fixed workload.

| Day | Planned date | Study window (IST) | Hours | Prerequisites | Syllabus | Show from memory or in the lab |
| --- | --- | --- | --- | --- | --- | --- |
| [11](day-11/README.md) | Sat 26 Dec 2026 | 07:30–11:30 | 4 h | 01 | **Concurrency primitives.** Build a bounded blocking queue and a worker pool. | Capacity-one, interruption and clean shutdown cases. |
| [12](day-12/README.md) | Sun 27 Dec 2026 | 07:30–11:30 | 4 h | 11 | **DAG scheduler and fairness.** Topologically schedule work and exercise fair access. | Stable DAG order and a failed-parent/blocked-child trace. |
| [13](day-13/README.md) | Mon 28 Dec 2026 | 06:30–07:30 and 20:45–21:45 | 2 h | 03, 11 | **Single writer engine.** Give mutable matching state one owner and define admission and shutdown. | One-writer trace with accepted work drained. |
| [14](day-14/README.md) | Tue 29 Dec 2026 | 06:30–07:30 and 20:45–21:45 | 2 h | 13 | **Ring buffer.** Implement a bounded SPSC ring and reason about slot publication. | Wraparound, full/empty and ordered handoff. |
| [15](day-15/README.md) | Wed 30 Dec 2026 | 07:00–09:00 | 2 h | 13 | **Partitioning & backpressure.** Preserve per-symbol order under a shared resource budget. | Concurrent hot-symbol and overload results. |
| [16](day-16/README.md) | Thu 31 Dec 2026 | 07:00–09:00 | 2 h | 11 | **JVM diagnostics.** Inspect an owned JVM with JFR, thread dumps and GC/allocation signals. | One diagnostic capture tied to a concrete hypothesis. |
| [17](day-17/README.md) | Fri 01 Jan 2027 | 07:00–09:00 | 2 h | 14, 16 | **Benchmarking.** Use JMH and compare before/after synthetic ITCH decoding. | Comparable baseline and revised runs with settings and outputs consumed. |

## Durability and restore

**Days 18–23 · 16 hours.** Make a log replayable, publish a snapshot, restore verified bytes and schedule the workflow.

| Day | Planned date | Study window (IST) | Hours | Prerequisites | Syllabus | Show from memory or in the lab |
| --- | --- | --- | --- | --- | --- | --- |
| [18](day-18/README.md) | Sat 02 Jan 2027 | 07:30–11:30 | 4 h | 13 | **WAL & durability.** Append sequenced events, force durability and read torn-tail records. | Crash-window trace and valid replay prefix. |
| [19](day-19/README.md) | Sun 03 Jan 2027 | 07:30–11:30 | 4 h | 18 | **Snapshots.** Version snapshots, publish safely and replay after a watermark. | Exact replay boundary and corrupted-snapshot rejection. |
| [20](day-20/README.md) | Mon 04 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 11, 18 | **Parallel file copy.** Copy bounded chunks in parallel using positional file I/O. | Short-I/O trace and byte-identical file comparison. |
| [21](day-21/README.md) | Tue 05 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 20 | **Backup and checksums.** Store hashed chunks and publish a verified manifest. | Dedup count and corruption detection. |
| [22](day-22/README.md) | Wed 06 Jan 2027 | 07:00–09:00 | 2 h | 19, 21 | **Incremental restore.** Restore into staging, validate bytes and publish atomically. | Clean restore and unchanged destination after a bad chunk. |
| [23](day-23/README.md) | Thu 07 Jan 2027 | 07:00–09:00 | 2 h | 12, 22 | **Backup scheduler.** Reuse the DAG to coordinate snapshot, copy, verify and publish. | Failed-copy trace proving the publish callback never ran. |

## Packaging, connectivity and failover

**Days 24–30 · 18 hours.** Follow an order across build modules, process boundaries, message delivery and leader epochs.

| Day | Planned date | Study window (IST) | Hours | Prerequisites | Syllabus | Show from memory or in the lab |
| --- | --- | --- | --- | --- | --- | --- |
| [24](day-24/README.md) | Fri 08 Jan 2027 | 07:00–09:00 | 2 h | 05 | **Spring Boot boundary.** Assemble Maven BOM, core, plugin, runtime and runnable JAR; trace sync and async paths. | One order ID across the in-process plugin and a separate consumer JVM. |
| [25](day-25/README.md) | Sat 09 Jan 2027 | 07:30–11:30 | 4 h | 24 | **FIX transport.** Separate FIX session sequence, heartbeat and resend from business identity; try OUCH loopback. | Sequence-gap trace plus the order receipt and retry result. |
| [26](day-26/README.md) | Sun 10 Jan 2027 | 07:30–11:30 | 4 h | 18, 24 | **Kafka and read model.** Replay Kafka events into a durable inbox; reason about DB transactions and query plans. | One consumer effect after replay and rejection of a conflicting payload. |
| [27](day-27/README.md) | Mon 11 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 14, 15 | **Low-latency transport.** Use Aeron IPC publication and subscription with bounded offer retries. | Observed backpressure and ordered drain. |
| [28](day-28/README.md) | Tue 12 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 06, 25, 27 | **Market data stream.** Recover an ITCH gap and gate OUCH entry through Aeron. | Recovered watermark, stable retry receipt and one reservation. |
| [29](day-29/README.md) | Wed 13 Jan 2027 | 07:00–09:00 | 2 h | 18 | **Replication.** Replicate a sequenced durable log and resume from a confirmed prefix. | Replica catch-up with equal committed bytes after restart. |
| [30](day-30/README.md) | Thu 14 Jan 2027 | 07:00–09:00 | 2 h | 29 | **Failover and fencing.** Promote an epoch and fence stale writers at the mutation boundary. | Old-epoch write rejected even with a fresh command. |

## Runtime, delivery and operations

**Days 31–40 · 28 hours.** Inspect a running process, design for recovery, ship locally and build evidence-backed diagnostics.

| Day | Planned date | Study window (IST) | Hours | Prerequisites | Syllabus | Show from memory or in the lab |
| --- | --- | --- | --- | --- | --- | --- |
| [31](day-31/README.md) | Fri 15 Jan 2027 | 07:00–09:00 | 2 h | 01 | **Linux and networking.** Connect Linux process, memory and TCP behavior to bounded frame parsing. | Process observation and fragmented/truncated frame checks. |
| [32](day-32/README.md) | Sat 16 Jan 2027 | 07:30–11:30 | 4 h | 23, 30 | **Distributed failure lab.** Exercise disconnected recovery, backup assumptions and RPO/RTO. | Observed recovery budget with measurement assumptions. |
| [33](day-33/README.md) | Sun 17 Jan 2027 | 07:30–11:30 | 4 h | 17, 32 | **System design & observability.** Expose metrics, design an SLO and respond to an incident. | Valid scrape or lab metric output, evidence and recovery check. |
| [34](day-34/README.md) | Mon 18 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 24 | **Docker.** Package a non-root Docker image and implement graceful drain. | Runtime user, smoke request and clean shutdown. |
| [35](day-35/README.md) | Tue 19 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 26, 34 | **Compose.** Run local services with Compose profiles, volumes and resource budgets. | Local slice and named-volume state across restart. |
| [36](day-36/README.md) | Wed 20 Jan 2027 | 07:00–09:00 | 2 h | 31, 34 | **Kubernetes.** Deploy to kind with probes, resource settings and persisted state. | Replacement Pod becomes ready and sees its retained state. |
| [37](day-37/README.md) | Thu 21 Jan 2027 | 07:00–09:00 | 2 h | 36 | **K8s deployment & CI.** Test a delivery pipeline, rollout and rollback after failed readiness. | Rendered config, rollout evidence and smoke or rollback result. |
| [38](day-38/README.md) | Fri 22 Jan 2027 | 07:00–09:00 | 2 h | 36 | **AWS and IaC.** Compare AWS compute choices and use local OpenTofu and Moto recipes. | Plan, loopback test output and cleanup conditions. |
| [39](day-39/README.md) | Sat 23 Jan 2027 | 07:30–11:30 | 4 h | 33, 38 | **Cloud + agent diagnostics.** Expose authorized, read-only diagnostics through MCP. | Allowed read, denied read and evidence transcript. |
| [40](day-40/README.md) | Sun 24 Jan 2027 | 07:30–11:30 | 4 h | 39 | **Agentic AI.** Evaluate a deterministic baseline and optional model-assisted triage. | Supported diagnosis, missing-evidence case and reviewer decision. |

## Integration and senior assessments

**Days 41–45 · 10 hours.** Prove the capstone, reimplement under time pressure, design from a blank page and defend decisions.

| Day | Planned date | Study window (IST) | Hours | Prerequisites | Syllabus | Show from memory or in the lab |
| --- | --- | --- | --- | --- | --- | --- |
| [41](day-41/README.md) | Mon 25 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 05, 18, 26, 28, 30 | **Capstone integration.** Commit one order, kill the primary, fence it, retry via OUCH and replay to Kafka. | Original receipt, one fill, one settlement and one persistent consumer effect. |
| [42](day-42/README.md) | Tue 26 Jan 2027 | 06:30–07:30 and 20:45–21:45 | 2 h | 12, 19, 20 | **Timed system coding.** Solve concurrency and file-I/O exercises closed-book under two timers. | Independent code and scored review of short I/O or interruption. |
| [43](day-43/README.md) | Wed 27 Jan 2027 | 07:00–09:00 | 2 h | 10, 26, 33 | **Bank FX and backend HLD.** Design bank FX pricing/execution and an unfamiliar multi-tenant backend. | Two timed boards with capacity estimates, isolation and failure handling. |
| [44](day-44/README.md) | Thu 28 Jan 2027 | 07:00–09:00 | 2 h | 41 | **Hiring manager and behavioural.** Rehearse behavioral evidence, ownership and project trade-offs. | Six truthful story prompts, two project deep dives and rubric feedback. |
| [45](day-45/README.md) | Fri 29 Jan 2027 | 07:00–09:00 | 2 h | 37, 40, 42, 43, 44 | **Final exam and demo.** Defend the integrated system in the oral exam and demo. | Observed results by round, an explained failure trace and one retry target. |

## Capstone tracks and assessment

Day 41’s core order-flow implementation uses Day 05 settlement and Day 18 durable receipts. The combined exercise then uses the Day 28 feed-gap and order retry path, Day 30 fencing and Day 26’s durable Kafka inbox. The **bank FX variant** uses Day 10 and Day 18 to demonstrate booking, hedging and restore. These are choices within the same two-hour slot. Follow the [Day 41 brief](day-41/README.md) for the exact commands and alternate tracks.

The recurring [DSA prompts](DSA.md), [closed-book checkpoints](ASSESSMENTS.md#phase-practicals-and-weekly-closed-book-checkpoints), [21 senior rounds](SENIOR_ROUNDS.md) and [AI engineering exercises](../ai-harness/README.md#course-plan) take place within the listed study blocks. Use the [competency matrix](SKILL_MATRIX.md) to find a skill and the [progress tracker](PROGRESS.md) to record a result supported by an actual test, trace or scored attempt.
