# Semester timetable

16 December 2026 through 29 January 2027, Asia/Kolkata. There are 33 weekdays at 2 hours and 12 weekend days at 4 hours, totaling 114 hours. Dates are planned slots. Actual evidence determines progress.

Phases cover venue and bank (01–10), Java and latency (11–17), storage and integration (18–26), distributed behavior and observability (27–33), infrastructure and agents (34–40), and final exams (41–45).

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
| H4 | 10:30–11:30 | Practical: match and cancel orders end-to-end; DSA interval exercise; resume/referral draft and commit | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Closed-book trace, interval drill and application-material draft |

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
| H2 | 20:45–21:45 | Aggregate bid/ask for EUR/USD, validate crossed/stale data; sliding-window drill; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Best bid/ask example including crossed-market rejection |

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
| H2 | 08:00–09:00 | Reconcile fills, currency signs and exposure; hash map DSA; referral follow-up | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Position reconciliation, selected duplicate trace and private tracker entry |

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
| H3 | 09:30–10:30 | Practice fair reader-writer lock or group access; compare starvation and interruption | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Fair reader/writer contention trace or paper timeline |
| H4 | 10:30–11:30 | Test deterministic concurrency and fail-fast behavior; topo-sort mock; artifact + commit | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Failure propagation test and scheduler checkpoint notes |

## [Day 13 — Mon 28 Dec 2026 — Single writer engine (2h)](day-13/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Route concurrent command producers into one event processing thread; state ownership | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Writer ownership and bounded admission trace |
| H2 | 20:45–21:45 | Test races, sequencing and bounded backlog; compare synchronized baseline; DSA queue; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Rejected overflow, monotonic admitted sequence and completed futures |

## [Day 14 — Tue 29 Dec 2026 — Ring buffer (2h)](day-14/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement simple SPSC bounded ring with clear memory ordering; compare queue | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | SPSC publication/reclamation sequence diagram |
| H2 | 20:45–21:45 | Verify wrap-around/full/empty; explain volatile/CAS/happens-before; avoid unsafe MPSC claims; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Correct wrap, full and empty tests plus cross-thread transfer result |

## [Day 15 — Wed 30 Dec 2026 — Partitioning & backpressure (2h)](day-15/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Partition by instrument; bounded admission, timeout and reject strategy | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Partition/constraint sketch and in-flight reservation model |
| H2 | 08:00–09:00 | Test independent symbols, fairness, shared risk constraints; DSA resource allocator; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Independent instrument sequence and shared budget rejection results |

## [Day 16 — Thu 31 Dec 2026 — JVM diagnostics (2h)](day-16/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Run load, JFR and jcmd/jstack; inspect GC, allocation and thread state | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Owned JVM PID, one Flight Recording or thread dump |
| H2 | 08:00–09:00 | Record JFR findings; reproduce allocation pressure; DSA LRU; explain CPU cache/false sharing | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Two timestamped observations, hypothesis and an LRU trace |

## [Day 17 — Fri 01 Jan 2027 — Benchmarking (2h)](day-17/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Add JMH comparison of synchronized, queue and ring baseline; warmup and forks | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | JMH configuration and warmup/fork choices |
| H2 | 08:00–09:00 | Record throughput and latency percentiles with honest methodology; identify bottleneck; review concurrency | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Sample JSON and one fair workload comparison or a documented tool blocker |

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
| H2 | 20:45–21:45 | Test exact bytes, offsets, empty file, partial final chunk; explain fd and page cache; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Byte equality, empty-copy and short-read results |

## [Day 21 — Tue 05 Jan 2027 — Backup and checksums (2h)](day-21/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Implement chunk hashing, manifest and content-addressed dedup in disposable store | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Repeated chunk hash/size table and persisted manifest |
| H2 | 20:45–21:45 | Test repeated backup, changed chunk, corruption detection; DSA hash/rolling-hash discussion; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Corrupt manifest or chunk rejected and unique chunk count |

## [Day 22 — Wed 06 Jan 2027 — Incremental restore (2h)](day-22/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Restore from manifest, verify checksums, safe atomic publish; measure storage saving | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Clean verified restore and dedup ratio |
| H2 | 08:00–09:00 | Inject corruption into test copy and verify rejection; practice file transfer follow-ups; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Existing output preserved after corruption test |

## [Day 23 — Thu 07 Jan 2027 — Backup scheduler (2h)](day-23/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Reuse DAG pool to schedule snapshot, parallel copy, verify, publish; fail closed | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Backup DAG and ordered callback log |
| H2 | 08:00–09:00 | Test parent failures/cancellation; compare backup/replication; practice distributed word count HLD; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Failed-copy BLOCKED outcomes and distributed word count sketch |

## [Day 24 — Fri 08 Jan 2027 — Spring Boot boundary (2h)](day-24/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Expose REST order/quote submission and health endpoint; hand commands to engine | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | HTTP route and engine ownership sketch |
| H2 | 08:00–09:00 | Run HTTP tests for invalid input/idempotency; compare hot path vs control plane; DSA; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Invalid, exact retry and conflicting retry HTTP results |

## [Day 25 — Sat 09 Jan 2027 — FIX transport (4h)](day-25/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Create local QuickFIX/J initiator/acceptor; learn session sequence, heartbeat, execution report | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Loopback FIX session and Logon trace |
| H2 | 08:30–09:30 | Send synthetic message and process response; test duplicate/expired client action | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | NewOrderSingle to ExecutionReport and duplicate ID outcome |
| H3 | 09:30–10:30 | Add simple socket lab TCP vs UDP; observe local traffic with available Linux tools | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Local TCP frame and UDP datagram observation |
| H4 | 10:30–11:30 | DSA graph drill; checkpoint 4: explain FIX vs Kafka vs direct transport; commit | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | FIX/Kafka comparison and checkpoint grade |

## [Day 26 — Sun 10 Jan 2027 — Kafka and read model (4h)](day-26/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Run single broker profile; define topic partition keys and event contract | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Topic, partition key and committed event envelope |
| H2 | 08:30–09:30 | Publish committed trade events, consume read model with deduplication and offsets | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Four offset/event rows with dedup position |
| H3 | 09:30–10:30 | Pause/restart consumer; observe lag, retries and duplicates; optionally PostgreSQL read model | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Restart/lag observation or optional PostgreSQL duplicate check |
| H4 | 10:30–11:30 | Write consumer test, DSA ordered windows; viva on at-least-once and transactional outbox; commit | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Projection suite and at-least-once/outbox viva |

## [Day 27 — Mon 11 Jan 2027 — Low-latency transport (2h)](day-27/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Learn why Aeron/Disruptor differs from Kafka; run scoped transport or library experiment | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Pinned Disruptor experiment command and equal-work definition |
| H2 | 20:45–21:45 | Measure loopback vs queue under same constraints; record honest limitations; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Same-mode JMH result file or observed environment blocker |

## [Day 28 — Tue 12 Jan 2027 — Market data stream (2h)](day-28/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Add minimal client stream endpoint or CLI events; query current book/trades | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Bounded quote-feed snapshot and cursor contract |
| H2 | 20:45–21:45 | Test slow consumer, bounded buffers and snapshots; DSA cache; connect whole vertical slice | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Slow-subscriber reconnect, too-old cursor and current quote evidence |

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
| H3 | 09:30–10:30 | HLD: design scalable backup/file transfer or distributed task system; diagrams and estimates | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Backup or transfer HLD with capacity and failure estimates |
| H4 | 10:30–11:30 | Closed-book Rubrik coding: scheduler or positional file-copy; DSA; review actual project story | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Timed coding checkpoint output and private project story evidence |

## [Day 33 — Sun 17 Jan 2027 — System design & observability (4h)](day-33/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Draw bank–venue–journal–bus architecture and failure boundaries | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Bank/venue architecture and failure-boundary diagram |
| H2 | 08:30–09:30 | Define SLOs, metrics (queue lag, P99, throughput, GC), logs, traces and alerts | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | SLO definition and metric names/units |
| H3 | 09:30–10:30 | Instrument app and create minimal Prometheus/Grafana configuration or local metrics view | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Scrape/readiness output and dashboard observation |
| H4 | 10:30–11:30 | Run fault scenario, diagnose via metrics; interview mock and checkpoint 5 | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Induced lab symptom, diagnosis and checkpoint score |

## [Day 34 — Mon 18 Jan 2027 — Docker (2h)](day-34/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Write multi-stage Dockerfile; non-root runtime, small heap and health checks | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Non-root image user, base reference and smoke output |
| H2 | 20:45–21:45 | Run container, inspect network/storage, test graceful stop; DSA; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Graceful stop evidence and state-volume observation |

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
| H2 | 08:00–09:00 | Inspect resource limits and readiness failures; DSA; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Readiness failure evidence and rollback observation |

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
| H4 | 10:30–11:30 | Practice cloud/DevOps interview; build runbook and CI check; checkpoint 6 | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Operator runbook, score and one falsification test |

## [Day 40 — Sun 24 Jan 2027 — Agentic AI (4h)](day-40/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:30–08:30 | Integrate optional Spring AI/local Ollama; implement evidence-based diagnostic workflow | 00–10 reading · 10–50 implement · 50–55 save evidence · 55–60 break | Rule-based baseline and optional local-model comparison |
| H2 | 08:30–09:30 | Inject safe latency scenario and verify diagnosis against facts; test hallucination/missing data | 00–18 contract/failure check · 18–48 DSA · 48–55 log · 55–60 break | Malformed/missing evidence and safe latency trace |
| H3 | 09:30–10:30 | Add read-only MCP tool contracts, error handling, tool limits and human approval for remediation | 00–08 plan · 08–50 lab · 50–55 measure/verify · 55–60 break | Read-only tool schema and human approval flow |
| H4 | 10:30–11:30 | Demonstrate agent incident triage; AI/MCP interview mock, DSA review and commit | 00–05 reset · 05–30 practical or viva · 30–50 rerun/reflect · 50–55 commit · 55–60 break | Triage score, measured evidence and next investigation |

## [Day 41 — Mon 25 Jan 2027 — Capstone integration (2h)](day-41/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Run compact end-to-end demo: market data → quote → trade → hedge → journal → backup | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | RFQ ID, client price, hedge fill and journal watermark |
| H2 | 20:45–21:45 | Restore from backup and record benchmark/metrics/limitations; prepare truthful portfolio README; commit | 00–10 tests · 10–30 DSA · 30–45 career draft or tracker · 45–55 viva/commit · 55–60 break | Persisted manifest restore, byte comparison and portfolio draft |

## [Day 42 — Tue 26 Jan 2027 — Timed system coding (2h)](day-42/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | 45-minute closed-book DAG scheduler or bounded queue + follow-ups | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Round I timer, DAG or queue code and failure case |
| H2 | 20:45–21:45 | 45-minute timed positional copy/snapshot map or RW lock; score correctness, interruptions, complexity | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Round II timer, positional copy or snapshot attempt and interrupt/short-I/O result |

## [Day 43 — Wed 27 Jan 2027 — HLD, DSA and debugging (2h)](day-43/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | 45-minute HLD: resilient distributed backup or FX pricing/execution service and sizing | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Whiteboard with sizing, failure domain and recovery target |
| H2 | 08:00–09:00 | Timed medium-hard DSA plus JVM/OS debugging exercise; review gaps; no solutions before attempt | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Timed path solution and prioritized JVM/OS diagnosis |

## [Day 44 — Thu 28 Jan 2027 — Hiring manager and behavioural (2h)](day-44/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Draft two truthful project deep dives; design choices, metrics, incidents, mentoring and impact | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Two private story outlines with personal ownership and evidence |
| H2 | 08:00–09:00 | 45-minute HM mock with follow-up; prepare why Rubrik, why FX, compensation and notice period; referral review | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | HM score, truthful scale answer and actionable follow-up notes |

## [Day 45 — Fri 29 Jan 2027 — Final exam and demo (2h)](day-45/README.md)

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Closed-book integrated mock: correctness, concurrency, OS, pricing and recovery; defend architecture | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Closed-book score and integrated failure trace |
| H2 | 08:00–09:00 | Run verified capstone demo, score all round rubrics, list remaining gaps and next interview actions; final commit | 00–05 setup · 05–50 closed-book task · 50–55 evidence/score · 55–60 notes | Replayed capstone evidence, round scores and explicit gaps |
