# Validation

Observed on 16 December 2026, Asia/Kolkata. Java builds ran from a fresh local clone of the project on Windows 11 with Temurin 21.0.12+8, Maven Wrapper 3.3.4 and Maven 3.9.16. Windows `JAVA_HOME` originally pointed to Java 17, so the verification shell pointed it to the Java 21 installation on `PATH`. See [setup](docs/runbooks/SETUP.md) for the session-only command.

| Surface | Observed result |
|---|---|
| Learner default build and smoke | Three baseline tests passed. JAR printed `BASELINE OK seed=42 EUR/USD bid=110001 ask=110016 learner scaffold`. |
| Learner exercises | Day 01 independently raised its three intended TODO failures. All 45 learner suites (65 cases) reached known TODO failures. The three baseline cases also passed in the aggregate run. |
| Reference core | All 65 cases across 45 suites passed. Each reference acceptance suite is byte-identical to its learner fixture. |
| Reference adapters | Clean reactor build passed. Real loopback Spring HTTP exercised health, valid RFQ, invalid order, duplicate retry and payload conflict. QuickFIX/J completed logon/order/report and rejected the second business action. Kafka codec test passed. |
| Course structure | 45 dated lessons, 114 hourly timetable entries, 114 matching Asia/Kolkata calendar events, and 583 local Markdown links checked. |
| Capstone and restore | Quote 1 at 110005 ticks, hedge filled 10 base units, two forced journal frames, restored net bank inventory zero. Original, direct restore, separate-process manifest restore and secondary files were byte-identical. Replay recovered one complete frame after truncation of a copy and rejected a complete corrupted frame. Repeated replica synchronization left watermark 2. |
| Kafka broker | Apache Kafka 4.1.2 binary ran in a disposable loopback process with a single broker/controller. A new topic received four records. Consumer reached offset 4, recorded two duplicate business events and projected zero net base units. The process was stopped after validation. |
| Performance tools | JMH smoke executed monitor, queue, SPSC and Disruptor with one fork, no warmup and one 200 ms measurement. JFR recorded and summarized a bounded synthetic run. These checks establish that the tools run. |
| Local operations and AWS mocks | Three MCP tests, two Moto S3 tests, and the local TCP/UDP fixture passed. OpenTofu 1.11.2 validated after provider-only initialization, and two plan assertions passed under a mocked AWS provider. |
| Platform configuration | All Compose profiles parsed with `config --quiet`. Helm lint and template rendering passed. Git Bash parsed the shell scripts and ran the pinned wrapper and Day 01 test command. |

## Reproduce the core checks

```powershell
.\mvnw.cmd -B clean verify
java -jar target/trading-lab.jar smoke
.\mvnw.cmd -B -f reference/pom.xml clean verify
.\mvnw.cmd -B -f reference/adapters/pom.xml clean verify
py -3 scripts/check_course.py
```

The aggregate learner exercise profile is intended to fail on the starter. Use `.\scripts\lesson.ps1 01` to run Day 1 in isolation. For coverage of all intended failures, run `.\mvnw.cmd -B -Pexercises test` followed by `py -3 scripts/check_course.py --expected-red`.

## Limits of this validation

Windows had no installed WSL Linux distribution, and the Docker client could not reach the daemon. Image build/start, Compose service runtime, PostgreSQL execution, kind application and Kubernetes restart/rollback remain unverified. Kafka runtime evidence used a local Java broker with the same Kafka version. The optional Ollama response and hosted GitHub Actions workflow were outside this local run. The AWS provider test and Moto traffic were mocked throughout. No live cloud or trading calls, registry publication, Git push or recruiter contact occurred.

See [scope](SCOPE.md) for the limitations of each implementation and the learning extensions.

## Senior rounds update

The updated timetable and calendar were checked against all 114 existing hourly slots. The checker verified 21 round assignments totaling 800 minutes within those slots, interval boundaries, no overlap, and the two additional learner/reference test-suite pairs. On Windows, the three learner smoke tests passed, the four supplemental learner cases reached their expected TODO exceptions, and all 69 reference tests passed.

The SQL fixture and reference queries ran in PostgreSQL compiled to WebAssembly. The repeatable seed, ranking result, two EXPLAIN plans and sequential duplicate/conflict outcomes passed. The Docker-hosted two-session concurrency exercise and kind rollout remain unverified on this host. The dashboard was exercised on an isolated progress copy; see the [dashboard guide](frontend/README.md).

## Day 41 venue order flow

On 17 December 2026 IST, the Windows reference build and the Linux reference image build each passed all 72 tests. The new [Day 41 lab](curriculum/day-41/README.md) used a loopback TCP client and killed a child JVM after commit and before its reply. Restart replayed one committed command, and the retry returned the original receipt, one fill, the expected buyer and seller balances, and identical journal bytes. The learner build and smoke passed. All four Day 41 learner cases reached their intended TODO failures. The dashboard and calendar still contain 45 days and 114 planned hours.

## Day 24 Maven lab

On 17 December 2026 IST, the [Maven lab](connectivity/messaging/maven-lab/README.md) reference reactor passed both packaged-JAR Failsafe tests on Windows and containerized Linux. The approval trace matched the order ID across the synchronous risk call, publisher thread, and a consumer in a different JVM. The rejection trace opened no connection to the async peer. The untouched learner reactor packaged both JARs and reached the expected missing-provider failures. In a disposable learner copy, the POM edits exposed the runtime TODO, and incremental verification passed both tests after the method was implemented. The course checker validated all 114 scheduled blocks.

## Kafka order replay

On 17 December 2026 IST, the [Kafka bridge](docs/runbooks/INTEGRATIONS.md#kafka-order-replay-lab) passed the inbox unit test and both process integration tests on a disposable, single Kafka 4.1.2 broker. The clean reference reactor also passed all 72 core tests and both Day 24 process tests. Separate publisher invocations sent one real Day 41 receipt at offsets 0 and 1 and left the source journal bytes unchanged. After a consumer exit immediately following the durable write, replay reported two duplicate records, one effect and five units. Rebuilding an empty inbox produced identical bytes and one Day 24 consumption trace. The untouched learner build reached the intended inbox TODO.

## Day 41 etcd election and fencing

On 17 December 2026 IST, all three [failover tests](curriculum/src/etcd-test/java/org/tradinglab/exchange/Day41FailoverExerciseTest.java) passed against native and Docker Compose etcd 3.6.11. A competing claim preserved the first lease and epoch. The primary renewed its lease while blocked before TCP acknowledgement, then was killed. The promoted standby returned `RECEIPT 1 7 110004 5`, held the fill count at one, and preserved both balances and the journal record. A second test revoked a live primary's lease, promoted a replacement with the same node name, and rejected order 8 at the old port with `FENCED`. The replacement alone committed sequence 2. In a disposable learner checkout, removing only the epoch comparison made order 8 commit at sequence 2 and failed the stale-writer test.

The learner baseline build and smoke passed, the original and etcd Day 41 learner suites reached their intended TODOs, and the completed learner variant passed in the disposable checkout. All 72 existing reference cases and both live Kafka replay cases passed, including the file-backed Day 41 replay. Course validation and the dashboard confirmed 45 days, 114 hourly blocks and the updated two-hour Day 41. The optional GitHub workflow job passed local Actionlint validation.

## Day 41 etcd to Kafka crash replay

On 17 December 2026 IST, the reference bridge passed all three live Kafka cases against Docker Compose Kafka 4.1.2 and etcd 3.6.11. The [combined Day 41 test](reference/maven-lab/kafka-bridge/src/test/java/org/tradinglab/mavenlab/kafka/OrderKafkaReplayIT.java) killed the primary JVM after its commit marker and before its TCP acknowledgement. The standby took a higher epoch and restored one fill. The first publisher read etcd and sent the receipt before the client retried. The retry returned the original receipt, and a second publisher sent the same key at offset 1. The Day 24 handler ran once across both consumer processes. The second consumer replay preserved identical inbox bytes and reported `nextOffset=2 duplicates=2 effects=1 units=5`.

All 72 existing reference tests and the 3 standalone etcd failover tests also passed. The learner baseline and smoke passed. With earlier prerequisites completed in a disposable checkout, the learner integration hit the intended publisher TODO and then passed when the missing implementation was supplied in that checkout. Course validation and the live dashboard showed the updated two-hour Day 41 inside the same 45 days and 114 hourly blocks. The progress file retained its original hash. A clean Kafka-only package contained no etcd classes and passed both original live replay cases.

## TradingLab 2.0 harness and evidence dashboard

On 18 December 2026 IST, course validation checked all 45 AI activities against their existing study blocks, all 48 competency tasks against real lesson days, and the 114 planned hours and 21 timed rounds. The learner baseline passed 3 tests and the executable smoke. Day 1 still reached its 3 intended learner TODO failures. The separate core reference passed all 72 tests and the existing MCP lab passed 3 tests.

The harness passed 9 synthetic gate fixtures, both reusable skills passed their schema validator, and the study-dashboard suite passed 9 tests. A headless Edge run against an isolated copy exercised the Day 1 practice view, competency evidence persistence, a baseline/assisted pair that computed a synthetic 2.00×, reload, and mobile viewport width. The real progress file kept the same bytes. This is local software verification. The synthetic run does not count as learner study or measured personal productivity.

## Concept companions and engineering journal

On 18 December 2026 IST, a headless Edge run with Mermaid 11.12.2 parsed and rendered all 19 diagrams across the concept companions, the engine architecture and the AI harness. The repository validator checked 45 lessons, 114 scheduled hours, 21 senior rounds and the local Markdown links. The live progress endpoint still returned zero logged sessions, and the progress file retained its previous hash. The engineering journal includes the first diagram render error and the successful rerun. These were documentation and learning-workflow checks.

## ITCH, OUCH, Aeron and decoder benchmark

On 18 December 2026 IST, the reference build with `aeron-ipc,exercises,itch-bench` passed 83 tests. Eleven cases cover these labs. ITCH tests repaired the gap by ordered replay and by a watermarked snapshot. A stale snapshot, replayed duplicate and invalid expected message left the previously committed book intact. OUCH sent real binary frames over loopback TCP and verified one reserve/release across duplicate Enter and Cancel requests, plus conflict, cap and malformed-frame cases. Aeron observed a real `BACK_PRESSURED` result from a stalled IPC subscriber. Polling let one pending fragment succeed, and all accepted IDs arrived once in order. The learner baseline passed 3 tests, and the targeted learner suites reached 9 intended TODO errors while 2 scaffold checks passed.

Both JMH packages built, and the learner JAR ran the copying baseline with its direct-decode TODO intact. The reference ran the two decoder methods in sample and throughput modes at one thread, two forks, two 1-second warmups and three 1-second measurements per fork. The table uses latency from sample mode and allocation from throughput mode. The host ran Windows 11 build 26300, Temurin 21.0.12+8 and an Intel Core Ultra 5 125H.

| Decoder path | p50 (ns/op) | p99 (ns/op) | Throughput (million ops/s) | Allocation (B/op) |
| --- | ---: | ---: | ---: | ---: |
| Copying | 100 | 300 | 48.0 | 96 |
| Direct | 100 | 100 | 165.2 | 40 |

Throughput varied across the six measured iterations. JMH reported 99.9% score errors of ±7.9 and ±64.6 million ops/s for copying and direct respectively. Latency samples were coarse on this host. Allocation dropped by 56 B/op in throughput mode, while both methods still returned a result record. This is a hot synthetic decode comparison. See the [reproduction commands](docs/runbooks/NATIVE_CONNECTIVITY.md#measure-before-and-after) and [trial notes](docs/engineering-journal/2026-12.md#2026-12-18--native-connectivity-and-decoder-trials).

Course validation and a read-only Edge run checked the four updated lesson routes, 45 days, 114 hours and 21 timed rounds. All 9 dashboard tests passed. Edge rendered the recovery diagram, and the progress file retained its previous hash.

## Day 28 Aeron feed and order retry

On 18 December 2026 IST, the embedded Aeron IPC test sent both the ITCH feed and OUCH requests through the same inbound stream. ITCH sequence 3 arrived after sequence 1. The book held 100 shares and new order admission returned `BOOK_UNAVAILABLE`. Replaying 2 and 3 restored the watermark to 3 and the resting order to 70 shares. Repeating sequence 3 left that quantity at 70.

The reply subscription was removed before submitting the eligible Enter. The venue processed it, reserved 400 units for one open order (4 shares at 100 price ticks each), and reported one unpublished reply. The test reconnected the subscription, forced another feed gap and retried the same OUCH reference with a new wire correlation. The reply returned `ACCEPTED` with the reservation still at 400. A changed payload returned `CONFLICT`. An unseen reference stayed blocked and a full cancel released the reservation once across two requests.

All 84 reference tests passed under `aeron-ipc,exercises`, and the 3 learner baseline tests passed. In a disposable learner checkout with the earlier prerequisites supplied, the test reached the intended Day 28 bridge TODO and then passed with the bridge implementation supplied there. The fresh dashboard API served the new Day 28 tasks inside 45 days, 114 hours and 21 rounds. Edge rendered the integration sequence diagram, and the progress-file hash matched its value before this change.

## Day 41 ITCH-to-OUCH durable replay over Aeron

On 18 December 2026 IST, `AeronDurableOrderFlowExerciseTest` passed against the real local Aeron IPC driver and a temporary Day 41 file journal. An ITCH gap blocked OUCH reference 7 with zero fills and unchanged balances. Replay restored sequence 3 and the expected market-data quantity of 70. With the reply subscription detached, the retried order committed once and the bridge counted one unpublished reply.

The test closed and reopened the Day 41 order owner in the same JVM. After a second feed gap, retrying OUCH reference 7 on a fresh wire correlation returned `RECEIPT 1 7 110004 5`. A changed body was rejected and an unfamiliar reference stayed blocked. Exactly one fill settled 5 units and moved 550,020 cash tick units from buyer to seller. The WAL bytes matched before and after the retry.

All 85 reference tests passed with `-Paeron-ipc,exercises`. The connectivity CI selection also passed all 13 cases locally, and the learner baseline passed 3 tests. A disposable learner checkout reached the expected adapter TODO and passed with the adapter implementation supplied after its prerequisites. Course validation and the fresh dashboard API confirmed 45 days, 114 hours and 21 rounds. The new Mermaid diagram rendered in Edge.

The gate-order negative control moved the freshness check ahead of receipt lookup in the disposable checkout. The retry then returned `BOOK_UNAVAILABLE` where the test required the committed receipt.

## Day 41 Aeron to etcd failover and Kafka replay

On 18 December 2026 IST, the reference reactor passed 88 core tests and all four live Kafka integration cases with zero skips. The combined lab used an embedded Aeron 1.49.2 IPC driver, separate primary and standby JVMs, loopback etcd 3.6.11 and loopback Kafka 4.1.2. The learner baseline passed 3 tests. See the [combined lab command](docs/runbooks/INTEGRATIONS.md#day-41-aeron-etcd-and-kafka-replay).

- ITCH sequence 3 arrived before 2. The venue blocked OUCH Enter with zero committed frames and reopened admission only after applying 2 and 3. The test then received the primary's receipt marker and killed its JVM before an Aeron reply was published.
- The standby took epoch 20 after epoch 17 and replayed one fill for 5 units at 110004 ticks. The buyer and seller settled 550,020 cash tick units once. The original OUCH reference returned `RECEIPT 1 7 110004 5` during another ITCH gap. A changed command conflicted and a fresh order was blocked. The etcd frame bytes and revision remained identical after retry.
- The publisher sent the receipt before the client retry at offset 0 and sent it again at offset 1. The first Day 24 consumer applied one effect. A new consumer replayed both offsets and reported `nextOffset=2 duplicates=2 effects=1 units=5`. The inbox bytes matched before and after replay.

A disposable checkout with the earlier learner prerequisites supplied reached the intended gateway wiring TODO, then passed the same live test with the implementation supplied there. Course validation and the fresh dashboard API confirmed 45 days, 114 hours and 21 senior rounds. Actionlint accepted the local workflow update and Edge rendered the new sequence diagram.
