# Semester timetable

16 December 2026 through 29 January 2027, Asia/Kolkata. There are 33 weekdays at 2 hours and 12 weekend days at 4 hours, totaling 114 hours. Dates are planned slots. Actual evidence determines progress. The [senior interview rounds](SENIOR_ROUNDS.md) use the timeboxes shown below.

Use the [Day 1–45 AI engineering overlay](../ai-harness/README.md#course-plan) in each lesson's existing block. Complete cold work before asking for a review. Record competency evidence and matched productivity trials in the dashboard.

Each lesson links to an optional [diagram and first-principles companion](../docs/learning/README.md) for its existing reading or viva block. Write material engineering results in the [journal](../docs/engineering-journal/README.md).

Phases cover venue and bank (01–10), Java and latency (11–17), storage and integration (18–26), distributed behavior and observability (27–33), infrastructure and agents (34–40), and final exams (41–45).

The [syllabus](SYLLABUS.md) shows which lessons each one builds on and why the scheduled order works.

## [Day 01 — Wed 16 Dec 2026 — Environment & baseline (2h)](day-01/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Check WSL, Java 21, Maven/Git; create learner scaffold; run smoke test | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Java 21 wrapper version and successful baseline smoke output |
| H2 | 08:00–09:00 | Read trading glossary, model Order/Trade and unit conventions; arrays/hashmap exercise; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Order/Trade invariant sheet, first failing/passing test transcript and Two Sum edge cases |

## [Day 02 — Thu 17 Dec 2026 — Order book (2h)](day-02/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Implement bid/ask price levels using ordered maps and FIFO; define price-time priority | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Side-specific ordering sketch and sample book |
| H2 | 08:00–09:00 | Test insertion and best prices; comparator/ordered-map DSA; viva on complexity; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Empty book, best prices and tie-level FIFO results |

## [Day 03 — Fri 18 Dec 2026 — Matching (2h)](day-03/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Implement compatible limit orders and trade generation; partial fill and remaining quantity | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Two-level marketable order trace and partial-fill runner |
| H2 | 08:00–09:00 | Test crossing, non-crossing, FIFO and price rules; heap drill; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | FIFO, same-price and non-crossing test evidence |

## [Day 04 — Sat 19 Dec 2026 — Order lifecycle (4h)](day-04/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Implement cancellation and order-ID index | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Cancellation state table and index sketch |
| H2 | 08:30–09:30 | Test duplicate ID, partial cancellation, invalid quantities and price ticks | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Duplicate, partial cancel and invalid quantity trace |
| H3 | 09:30–10:30 | Implement synthetic client generator and deterministic event seed; test conservation | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Reproducible seed log and quantity conservation total |
| H4 | 10:30–11:30 | Lifecycle practical and recruiter screen | 00–05 reset · 05–30 match/cancel and interval review · 30–45 recruiter mock · 45–55 record feedback and commit · 55–60 break | Match/cancel trace, recruiter pitch, three evidence claims and round-format questions |

## [Day 05 — Sun 20 Dec 2026 — Pre-trade risk (4h)](day-05/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Model available balances, credit/position limits, reservations/release | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Per-client reservation ledger for one buy and one sell |
| H2 | 08:30–09:30 | Validate before database-free hot path; test rejected orders and fill reconciliation | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Rejection and price-improvement reconciliation |
| H3 | 09:30–10:30 | Create simulator scenario with multiple clients; reconcile balance/positions | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Two-client conservation and balance totals |
| H4 | 10:30–11:30 | Closed-book checkpoint 1: order book plus risk; topological-sort primer; record gaps | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Checkpoint score and one evidence-backed miss |

## [Day 06 — Mon 21 Dec 2026 — FX market data (2h)](day-06/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Build venue tick adapter with bid/ask/sequence and staleness | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Venue timestamp/sequence fixture and stale boundary trace |
| H2 | 20:45–21:45 | Validate stale/crossed data, sliding-window DSA and ownership story | 00–10 tests · 10–30 DSA · 30–45 write ownership story · 45–55 viva and commit · 55–60 break | Quote tests and one private ownership story with an observed outcome |

## [Day 07 — Tue 22 Dec 2026 — Pricing engine (2h)](day-07/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement mid, spread, tick rounding, inventory skew; define buy/sell signs | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Worked mid/spread/skew cases and trader sign table |
| H2 | 20:45–21:45 | Test quote widening on size/volatility, skew direction and stale data; DSA ordered set; viva and commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Pricing tests including checked overflow and one ordered-set trace |

## [Day 08 — Wed 23 Dec 2026 — RFQ and streams (2h)](day-08/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Implement quote IDs, expiries, notional sizes, RFQ state machine and stream feed | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | RFQ states, exclusive TTL and quote stream sketch |
| H2 | 08:00–09:00 | Test expired quote, wrong client, duplicate acceptance; state transition exercise; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Wrong-client, duplicate, full-live-set and expiry case results |

## [Day 09 — Thu 24 Dec 2026 — Bank execution and P&L (2h)](day-09/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Book client trades against bank; inventory changes; mark-to-market and realized P&L convention | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Signed base/cash ledger and cost-basis explanation |
| H2 | 08:00–09:00 | Reconcile positions, hash-map drill and influence story | 00–10 tests · 10–30 DSA · 30–45 write influence/conflict story · 45–55 viva or referral note · 55–60 break | Trade reconciliation plus a private example of influence and disagreement |

## [Day 10 — Fri 25 Dec 2026 — Hedging and routing (2h)](day-10/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Route simulated hedge order to venue; select eligible liquidity and limit inventory | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Route decision table with both signs and no eligible liquidity |
| H2 | 08:00–09:00 | Demo end-to-end client RFQ → bank fill → hedge via venue; test failures; review spot vs forwards; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | RFQ-to-hedge trace and residual inventory after simulated fill |

## [Day 11 — Sat 26 Dec 2026 — Concurrency primitives (4h)](day-11/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Implement bounded blocking queue with lock/conditions | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Capacity-one queue trace including empty and full paths |
| H2 | 08:30–09:30 | Write contention tests, interrupt handling, while guard and shutdown; solve LeetCode-style producer/consumer | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Wake-up/interrupt result and producer-consumer DSA trace |
| H3 | 09:30–10:30 | Build custom worker pool around queue; define lifecycle/backpressure | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Worker lifecycle sketch and completed/failed task Futures |
| H4 | 10:30–11:30 | Closed-book queue + pool follow-ups on rejection, cancellation, timeout; DSA, checkpoint 2 | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Queue/pool checkpoint score and shutdown explanation |

## [Day 12 — Sun 27 Dec 2026 — DAG scheduler and fairness (4h)](day-12/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Build dependency graph, indegree and cycle detection | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Stable topological ordering and rejected cycle |
| H2 | 08:30–09:30 | Implement concurrent DAG scheduler with worker pool; propagate failure and cancel pending tasks | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Completed, failed and blocked nodes from one execution |
| H3 | 09:30–10:30 | Compare fair access and verify the scheduler's failure boundary | 00–08 plan · 08–38 fairness lab · 38–53 scheduler failure and interruption tests · 53–60 capture and break | Fair access trace and evidence that dependent tasks skip after failure |
| H4 | 10:30–11:30 | Cold Java coding I | 00–05 open prompt and blank editor · 05–50 unseen Java coding I · 50–55 score and commit · 55–60 notes | Runnable cold solution, own tests, changed constraint and score |

## [Day 13 — Mon 28 Dec 2026 — Single writer engine (2h)](day-13/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Route concurrent command producers into one event processing thread; state ownership | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Writer ownership and bounded admission trace |
| H2 | 20:45–21:45 | Verify one-writer ownership, queue drill and mentoring story | 00–10 tests · 10–30 DSA · 30–45 write mentoring story · 45–55 viva and commit · 55–60 break | Bounds and ownership tests plus a private mentoring outcome |

## [Day 14 — Tue 29 Dec 2026 — Ring buffer (2h)](day-14/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement simple SPSC bounded ring with clear memory ordering; compare queue | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | SPSC publication/reclamation sequence diagram |
| H2 | 20:45–21:45 | Verify wrap-around/full/empty; explain volatile/CAS/happens-before; avoid unsafe MPSC claims; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Correct wrap, full and empty tests plus cross-thread transfer result |

## [Day 15 — Wed 30 Dec 2026 — Partitioning & backpressure (2h)](day-15/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Partition by symbol with shared admission and verify saturation | 00–08 recap · 08–18 invariants · 18–43 implementation · 43–55 run independent-symbol and shared-budget tests · 55–60 evidence | Instrument sequences, rejection/failover trace and risk-limit observation |
| H2 | 08:00–09:00 | Two-problem online assessment | 00–05 read both prompts · 05–30 problem A · 30–55 problem B · 55–60 submit, score and log | Two Java submissions or smallest failing cases and the time spent on each |

## [Day 16 — Thu 31 Dec 2026 — JVM diagnostics (2h)](day-16/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Run load, JFR and jcmd/jstack; inspect GC, allocation and thread state | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Owned JVM PID, one Flight Recording or thread dump |
| H2 | 08:00–09:00 | Record JFR findings; reproduce allocation pressure; DSA LRU; explain CPU cache/false sharing | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Two timestamped observations, hypothesis and an LRU trace |

## [Day 17 — Fri 01 Jan 2027 — Benchmarking (2h)](day-17/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Benchmark ITCH decoding before and after removing the payload copy | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Copying baseline JSON, workload and JVM settings |
| H2 | 08:00–09:00 | Compare ITCH p50, p99, throughput and bytes per operation | 00–10 tests · 10–30 DSA · 30–45 compare sample and allocation data · 45–55 viva/commit · 55–60 break | Matched JMH runs and one limit of the comparison |

## [Day 18 — Sat 02 Jan 2027 — WAL & durability (4h)](day-18/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Define event schema, binary/text journal and sequence numbers; append and checksum | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Frame layout and forced append sequence |
| H2 | 08:30–09:30 | Implement replay and truncated-tail distinction; journal committed before durable ack | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Short-tail and full-frame CRC outputs |
| H3 | 09:30–10:30 | Crash/restart a disposable local demo; verify invariant and state equivalence | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Disposable WAL before/after restore and valid prefix |
| H4 | 10:30–11:30 | Solve DSA snapshot-array pattern; viva on fsync vs append, page cache, RPO/RTO | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Snapshot-array trace and page-cache viva notes |

## [Day 19 — Sun 03 Jan 2027 — Snapshots (4h)](day-19/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Implement versioned state snapshots at sequence N; replay N+1 onward | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Immutable snapshot at sequence N |
| H2 | 08:30–09:30 | Build snapshot map with point-in-time consistency; test concurrent readers and retention | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Retention boundary and concurrent-reader reasoning |
| H3 | 09:30–10:30 | Implement temp-write + atomic publication where supported; verify restore and manifest integrity | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Atomic publication path and loaded snapshot |
| H4 | 10:30–11:30 | Checkpoint 3: crash recovery and snapshot test; mock system coding questions; commit | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Crash-recovery checkpoint score with one failing fixture |

## [Day 20 — Mon 04 Jan 2027 — Parallel file copy (2h)](day-20/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement FileChannel positional read/write in chunks; handle short I/O and failure | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Disjoint offsets and a copy of a bounded sample |
| H2 | 20:45–21:45 | Verify short I/O, binary-search drill and incident story | 00–10 byte/EOF checks · 10–30 DSA · 30–45 write incident/failure story · 45–55 viva and commit · 55–60 break | Byte-equality/EOF trace and a private incident story with recovery evidence |

## [Day 21 — Tue 05 Jan 2027 — Backup and checksums (2h)](day-21/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement chunk hashing, manifest and content-addressed dedup in disposable store | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Repeated chunk hash/size table and persisted manifest |
| H2 | 20:45–21:45 | Test repeated backup, changed chunk, corruption detection; DSA hash/rolling-hash discussion; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Corrupt manifest or chunk rejected and unique chunk count |

## [Day 22 — Wed 06 Jan 2027 — Incremental restore (2h)](day-22/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Restore from manifest, verify checksums, safe atomic publish; measure storage saving | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Clean verified restore and dedup ratio |
| H2 | 08:00–09:00 | Corruption validation and cold Java coding II | 00–10 run corruption case · 10–55 unseen Java coding II · 55–60 score and commit | Prior restore preserved, runnable cold solution, changed constraint and score |

## [Day 23 — Thu 07 Jan 2027 — Backup scheduler (2h)](day-23/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Reuse DAG pool to schedule snapshot, parallel copy, verify, publish; fail closed | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Backup DAG and ordered callback log |
| H2 | 08:00–09:00 | Test parent failures/cancellation; compare backup/replication; practice distributed word count HLD; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Failed-copy BLOCKED outcomes and distributed word count sketch |

## [Day 24 — Fri 08 Jan 2027 — Spring Boot boundary (2h)](day-24/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Assemble a Maven runnable JAR and trace an order to a separate consumer | 00–10 reading · 10–20 draw build and process boundaries · 20–50 wire, package, and trace · 50–55 capture · 55–60 break | BOM and runtime dependency, runnable JAR, and one order ID across two PIDs |
| H2 | 08:00–09:00 | Low-level design, backward-compatible API change and review | 00–05 API baseline checks · 05–50 compatibility design/code/review mock · 50–55 evidence and commit · 55–60 break | Contract, tested compatibility diff, code review comments and rollback trigger |

## [Day 25 — Sat 09 Jan 2027 — FIX transport (4h)](day-25/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Create local QuickFIX/J initiator/acceptor; learn session sequence, heartbeat, execution report | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Loopback FIX session and Logon trace |
| H2 | 08:30–09:30 | Send synthetic message and process response; test duplicate/expired client action | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | NewOrderSingle to ExecutionReport and duplicate ID outcome |
| H3 | 09:30–10:30 | Implement OUCH enter and cancel over local TCP; exercise order retries and the risk limit | 00–08 plan · 08–50 implement and test · 50–55 measure/verify · 55–60 break | Loopback OUCH repeat and conflict evidence plus reservation balance |
| H4 | 10:30–11:30 | E-trading protocol round and checkpoint on transports | 00–05 open scenario · 05–30 FIX/late RFQ recovery round · 30–45 FIX vs Kafka vs TCP viva · 45–55 checkpoint grade and commit · 55–60 break | Session and trade reconciliation trace, venue risk escalation and checkpoint grade |

## [Day 26 — Sun 10 Jan 2027 — Kafka and read model (4h)](day-26/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Run a single broker and prepare the disposable SQL lab | 00–10 reading and prerequisites · 10–37 broker/topic/event contract · 37–52 prepare SQL lab · 52–60 record availability and break | Topic/partition design, event envelope and local PostgreSQL availability |
| H2 | 08:30–09:30 | Implement the durable Kafka order inbox and exercise replay | 00–23 order inbox and dedup test · 23–53 ordered-window DSA · 53–60 evidence and break | One durable order effect, a rejected ID conflict, and a DSA trace |
| H3 | 09:30–10:30 | PostgreSQL, transaction and messaging round | 00–05 open SQL lab · 05–55 SQL query/plan/dedup/crash round · 55–60 score and save evidence | Query and plans, duplicate transaction outcome, and commit/offset timeline |
| H4 | 10:30–11:30 | Crash and restart the Kafka consumer and defend the outbox boundary | 00–05 reset · 05–27 replay the Day 24 event on a broker · 27–45 crash, reopen and compare evidence · 45–55 viva and commit · 55–60 break | Broker offsets, duplicate count, durable effect and a reasoned outbox answer |

## [Day 27 — Mon 11 Jan 2027 — Low-latency transport (2h)](day-27/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Run Aeron IPC with a stalled subscriber and implement a bounded offer retry | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | BACK_PRESSURED and ordered receipt after the subscriber drains |
| H2 | 20:45–21:45 | Compare handoffs and write a design trade-off story | 00–12 JMH comparison · 12–30 DSA · 30–45 write trade-off story · 45–55 viva and commit · 55–60 break | Comparable result or blocker plus a private design decision and alternative |

## [Day 28 — Tue 12 Jan 2027 — Market data stream (2h)](day-28/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Recover an ITCH book and use its freshness to gate OUCH entry over Aeron IPC | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Book watermark, retry receipt and reservation before and after recovery |
| H2 | 20:45–21:45 | Verify the Aeron gap-and-retry flow and practise Java/Spring service fluency | 00–10 gap and retry tests · 10–35 Java and Spring failure-boundary round · 35–55 cache DSA and evidence · 55–60 break | ITCH replay and one OUCH reservation, transaction decision, cache trace |

## [Day 29 — Wed 13 Jan 2027 — Replication (2h)](day-29/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Replicate sequenced committed events to local secondary process; define ack policy | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Recorded primary and replica watermark before copy |
| H2 | 08:00–09:00 | Restart secondary, replay missing events and compare state; discuss lag and quorum; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Repeated synchronization and equal bytes after local restart |

## [Day 30 — Thu 14 Jan 2027 — Failover and fencing (2h)](day-30/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Design explicit leader epoch/fencing boundary, demonstrate stale-primary command rejection | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Resource-bound epoch check and stale-writer trace |
| H2 | 08:00–09:00 | Test partition and duplicate retry cases without claiming production consensus; DSA graph; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Conflicting retry rejection and partition assumptions |

## [Day 31 — Fri 15 Jan 2027 — Linux and networking (2h)](day-31/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Understand processes/threads, scheduling, virtual memory, TLB, page faults; inspect with available tools | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Process/thread and memory notes from an owned PID |
| H2 | 08:00–09:00 | fd, mmap/fsync, TCP socket, timeout; optionally strace/perf if WSL supports; viva and commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Line framing, timeout or EOF observation, and fd/VM viva |

## [Day 32 — Sat 16 Jan 2027 — Distributed failure lab (4h)](day-32/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Run primary/replica demo and simulate disconnect/slow consumer | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Primary-only ack and disconnected replica baseline |
| H2 | 08:30–09:30 | Test crash/replay, split-brain protection assumptions, RPO/RTO; document limits | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Replayed watermark, lost acks and measured service recovery |
| H3 | 09:30–10:30 | Cold HLD — resilient backup and restore | 00–05 open the prompt · 05–50 storage HLD and changed requirement · 50–55 grade and save board · 55–60 break | Backup/restore board with sizing, RPO/RTO, tenant isolation and metadata failure |
| H4 | 10:30–11:30 | Closed-book Rubrik coding: scheduler or positional file-copy; DSA; review actual project story | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Timed coding checkpoint output and private project story evidence |

## [Day 33 — Sun 17 Jan 2027 — System design & observability (4h)](day-33/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Draw bank–venue–journal–bus architecture and failure boundaries | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Bank/venue architecture and failure-boundary diagram |
| H2 | 08:30–09:30 | Define SLOs, metrics (queue lag, P99, throughput, GC), logs, traces and alerts | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | SLO definition and metric names/units |
| H3 | 09:30–10:30 | Instrument app and create minimal Prometheus/Grafana configuration or local metrics view | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Scrape/readiness output and dashboard observation |
| H4 | 10:30–11:30 | Production incident diagnosis, mitigation and communication | 00–05 open incident · 05–50 incident response and recovery round · 50–55 checkpoint score and postmortem · 55–60 break | Impact, rival hypotheses, measured or simulated mitigation, recovery check and update |

## [Day 34 — Mon 18 Jan 2027 — Docker (2h)](day-34/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Write multi-stage Dockerfile; non-root runtime, small heap and health checks | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Non-root image user, base reference and smoke output |
| H2 | 20:45–21:45 | Test graceful stop and practise the ambiguity/delivery story | 00–12 stop and volume check · 12–30 DSA · 30–45 write ambiguity/delivery story · 45–55 viva and commit · 55–60 break | Shutdown evidence plus a private delivery story with constraints and outcome |

## [Day 35 — Tue 19 Jan 2027 — Compose (2h)](day-35/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Add opt-in Compose profiles for app, Kafka, DB, mocks/metrics; constrain memory | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Rendered Compose config and profile memory totals |
| H2 | 20:45–21:45 | Demonstrate complete local vertical slice; validate persistent state, logs, cleanup; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Named volume survives restart or recorded daemon limitation |

## [Day 36 — Wed 20 Jan 2027 — Kubernetes (2h)](day-36/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Create single-node kind cluster; learn Pod/Deployment/Service/probes/requests/limits | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Named kind context, YAML and probe outputs |
| H2 | 08:00–09:00 | Deploy app; kill pod and verify restart and durable state; explain StatefulSet; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Pod deletion, new readiness and retained boot counter |

## [Day 37 — Thu 21 Jan 2027 — K8s deployment & CI (2h)](day-37/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Practice rolling update, config/secrets, rollback; write CI build/test/image workflow | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Rendered rollout manifests, CI run or equivalent local check |
| H2 | 08:00–09:00 | Controlled rollout, failed readiness and rollback | 00–05 prepare owned lab · 05–35 controlled rollout and rollback round · 35–50 deployment DSA or recruiter prep · 50–55 record evidence · 55–60 break | Readiness failure and rollback evidence with environment and abort criteria |

## [Day 38 — Fri 22 Jan 2027 — AWS and IaC (2h)](day-38/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Write OpenTofu plan for minimal VPC/IAM/ECR/S3 and EC2/EKS alternatives; cost preview | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Mocked plan/validation and cost comparison |
| H2 | 08:00–09:00 | Test AWS API integration locally with Moto; no credentials/paid provisioning by default; document deploy/destroy steps | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Loopback Moto hash and named cleanup checklist |

## [Day 39 — Sat 23 Jan 2027 — Cloud + agent diagnostics (4h)](day-39/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Review real AWS procedure, optional actual deployment ONLY with separate explicit cost/credential approval | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Cost approval boundary and dedicated scope review |
| H2 | 08:30–09:30 | Implement metrics/logs/queue/checksum inspection APIs as read-only | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Synthetic health/depth/lag/checksum tool evidence |
| H3 | 09:30–10:30 | Expose MCP tools and deterministic fake-agent integration; test authorization boundaries | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Read-only MCP transcript and rejected unknown call |
| H4 | 10:30–11:30 | Authorization, trust boundaries and cloud/agent checkpoint | 00–05 open access scenario · 05–35 defensive access review and tests · 35–50 cloud/MCP checkpoint and runbook · 50–55 evidence · 55–60 break | Allowed read, denied cross-tenant read, audit sketch and read-only tooling evidence |

## [Day 40 — Sun 24 Jan 2027 — Agentic AI (4h)](day-40/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Integrate optional Spring AI/local Ollama; implement evidence-based diagnostic workflow | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Rule-based baseline and optional local-model comparison |
| H2 | 08:30–09:30 | Inject safe latency scenario and verify diagnosis against facts; test hallucination/missing data | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Malformed/missing evidence and safe latency trace |
| H3 | 09:30–10:30 | Add read-only MCP tool contracts, error handling, tool limits and human approval for remediation | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Read-only tool schema and human approval flow |
| H4 | 10:30–11:30 | Technical lead alignment and AI-assisted engineering evaluation | 00–05 open scenario · 05–30 leadership and stakeholder round · 30–50 compare diagnostic outputs · 50–55 log both rounds · 55–60 break | Decision memo with owners, triage evaluation and one unsupported claim |

## [Day 41 — Mon 25 Jan 2027 — Capstone integration (2h)](day-41/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Wire risk, matching and the durable receipt, then attach the elected order owner to Aeron | 00–10 reading · 10–20 invariants · 20–35 order flow · 35–50 election and Aeron wiring · 50–55 capture · 55–60 break | Durable order identity, feed readiness and the lease-to-epoch trace |
| H2 | 20:45–21:45 | Trace ITCH recovery, primary crash, OUCH retry and Kafka replay, then complete the handoff | 00–10 feed gap and takeover · 10–15 OUCH retry · 15–25 Kafka replay · 25–50 reviewable handoff round or full-stack variant · 50–55 next action and commit · 55–60 break | Higher epoch, original receipt, one fill and settlement, and one Day 24 effect across two Kafka offsets |

## [Day 42 — Tue 26 Jan 2027 — Timed system coding (2h)](day-42/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | 45-minute closed-book DAG scheduler or bounded queue + follow-ups | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Round I timer, DAG or queue code and failure case |
| H2 | 20:45–21:45 | 45-minute timed positional copy/snapshot map or RW lock; score correctness, interruptions, complexity | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Round II timer, positional copy or snapshot attempt and interrupt/short-I/O result |

## [Day 43 — Wed 27 Jan 2027 — Bank FX and backend HLD (2h)](day-43/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Cold HLD — bank FX pricing and execution | 00–05 setup · 05–50 bank pricing/execution HLD · 50–55 evidence and score · 55–60 notes | RFQ-to-hedge board, time and capacity budget, partial-hedge recovery and score |
| H2 | 08:00–09:00 | Cold HLD — unfamiliar multi-tenant backend | 00–05 setup · 05–50 general backend HLD · 50–55 evidence and score · 55–60 notes | Unfamiliar-service board with tenant isolation, scaling, regional failure and score |

## [Day 44 — Thu 28 Jan 2027 — Hiring manager and behavioural (2h)](day-44/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Prepare six truthful stories and two project deep dives | 00–10 pick relevant examples · 10–30 sharpen six stories · 30–45 rehearse two project deep dives · 45–55 check evidence and team ownership · 55–60 break | Six private story prompts, two defensible project narratives and disclosable evidence |
| H2 | 08:00–09:00 | Hiring-manager, behavioural and project deep-dive round | 00–05 open hiring scenario · 05–50 behavioural and project deep dive · 50–55 score, fit and recruiter follow-up · 55–60 notes | HM score, truthful outcome evidence, technical trade-off and next action |

## [Day 45 — Fri 29 Jan 2027 — Final exam and demo (2h)](day-45/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Integrated senior oral and failure defence | 00–05 setup · 05–50 integrated oral and changed requirement · 50–55 evidence and score · 55–60 notes | Trade-to-recovery defence, one failure trace and one readiness gap |
| H2 | 08:00–09:00 | Capstone demo and senior-readiness review | 00–05 setup · 05–33 run and defend demo · 33–50 review evidence by round · 50–55 record one retry · 55–60 final notes | Capstone results, round-by-round evidence and next timed retry |
