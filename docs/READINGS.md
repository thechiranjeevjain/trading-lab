# TradingLab reading map

Use this map during the reading time already in the lesson. Most days leave about five minutes for an upstream source after the lab prerequisite. Pick one item and stop when that time ends. Days 42 and 43 are closed-book first. Open their references after your timed attempt.

1. **Predict.** Read the day’s check, close the reference and draw or calculate the outcome on paper.
2. **Build and test.** Write your own implementation or test trace. Use the named section to resolve one specific blocker, then return to the lab.
3. **Capture.** In the existing evidence slot, record what you expected, what happened and why you think it happened. Keep unexpected failures in the [engineering journal](engineering-journal/README.md).

The [concept companions](learning/README.md) explain the first principles in plain language and show the relevant diagrams. The [technology chronology](learning/HISTORY.md) explains what problem each technology was invented to solve. Use the [course and video shelf](#course-and-video-shelf) as an alternative inside a reading or review slot. Published protocol specifications describe upstream behavior. The lab briefs define the synthetic fixtures and acceptance criteria.

[Exchange and bank FX](#day-01) · [Java and latency](#day-11) · [Storage](#day-18) · [Messaging](#day-24) · [Failover](#day-29) · [Platform](#day-31) · [AI](#day-39) · [Capstone and interviews](#day-41)

## Day 01

[Java setup and units lesson](../curriculum/day-01/README.md)

**Read.** Start with the first record example. Use its constructor to ask where invalid order quantities should be rejected. [Dev.java, Using Records](https://dev.java/learn/records/)

**Try from memory.** Write an Order and a Trade signature from memory with a unit next to every numeric field. Predict one input the acceptance test should reject.

## Day 02

[Price-time order book lesson](../curriculum/day-02/README.md)

**Read.** Open the SortedMap overview and compare it with the Deque queue methods. [Dev.java, Maps](https://dev.java/learn/api/collections-framework/maps/) · [Java 21 Deque](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Deque.html)

**Try from memory.** Draw three orders at two prices. Mark the best bid, best ask and first order at a shared price.

## Day 03

[Crossing and partial fills lesson](../curriculum/day-03/README.md)

**Read.** Compare peek with poll. Look up the price and remaining quantity rules in the Day 03 brief. [Java 21 Deque](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Deque.html)

**Try from memory.** Trace one incoming order against two resting orders. Predict the trade price, remaining quantity and queue head before running a test.

## Day 04

[Cancel and order lifecycle lesson](../curriculum/day-04/README.md)

**Read.** Read the HashMap class description and the SplittableRandom constructor. Focus on lookup and repeatable inputs. [Java 21 HashMap](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html) · [Java 21 SplittableRandom](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/SplittableRandom.html)

**Try from memory.** Cancel a partially filled order on paper. Track the index entry, quantity still open and the replay seed.

## Day 05

[Risk and reservations lesson](../curriculum/day-05/README.md)

**Read.** Read the reserve/release and settlement examples, then look up multiplyExact. [TradingLab FX math](glossary/FX_MATH.md) · [Java 21 Math](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Math.html)

**Try from memory.** Calculate what is reserved at the limit and what is spent when the fill is cheaper. Write the balance invariant before coding.

## Day 06

[FX market data lesson](../curriculum/day-06/README.md)

**Read.** Start with base versus quote currency. Look up nanoTime for elapsed time and keep venue time separate in the fixture. [TradingLab FX math](glossary/FX_MATH.md) · [OANDA, Bid and Ask Price](https://help.oanda.com/us/en/faqs/bid-ask-price.htm) · [Java 21 System](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/System.html)

**Try from memory.** Label the units in one bid and ask. Predict the result just before and at the lab’s staleness boundary.

## Day 07

[FX pricing lesson](../curriculum/day-07/README.md)

**Read.** Work through the sections on mid, spread and rounding. Compare FLOOR and CEILING for directional rounding. [TradingLab FX math](glossary/FX_MATH.md) · [Java 21 RoundingMode](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/RoundingMode.html)

**Try from memory.** Calculate one bid and ask by hand, then change inventory sign and predict the skew. Add a case at a tick boundary.

## Day 08

[RFQ and streaming quotes lesson](../curriculum/day-08/README.md)

**Read.** Read Clock.fixed. Apply it to the Day 08 quote expiry rules. [Java 21 Clock](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Clock.html)

**Try from memory.** Draw requested, quoted, accepted and expired states. Test wrong client, duplicate acceptance or exact expiry with a controlled clock.

## Day 09

[Execution and P&L lesson](../curriculum/day-09/README.md)

**Read.** Read the position and P&L sections. Check decimal scale when converting display amounts. [TradingLab FX math](glossary/FX_MATH.md) · [Java 21 BigDecimal](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html)

**Try from memory.** Write the bank’s signed base position and quote cash after one client fill. Mark realized and unrealized P&L separately.

## Day 10

[Hedging and routing lesson](../curriculum/day-10/README.md)

**Read.** Use the CME explainer to distinguish a spot leg from a futures leg. Use the local fixtures for the routing rules. [CME FX Link, Replication of an FX Swap on YouTube](https://www.youtube.com/watch?v=NhfRMDRwOtM)

**Try from memory.** Work out the side, intended size and leftover inventory when the hedge partially fills.

## Day 11

[Bounded queues and monitors lesson](../curriculum/day-11/README.md)

**Read.** Read JLS §17.2 on wait sets, notification and interruption. [Java 21 Language Specification, threads and locks](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.2)

**Try from memory.** Simulate capacity one. Write the condition that a woken producer must recheck before inserting.

## Day 12

[DAG scheduling and fairness lesson](../curriculum/day-12/README.md)

**Read.** Find topological sorting in the MIT lecture list. Look up how ExecutorCompletionService returns completed tasks. Review after the cold attempt when scheduled. [MIT 6.006 lecture videos](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-spring-2020/video_galleries/lecture-videos/) · [Java 21 ExecutorCompletionService](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ExecutorCompletionService.html)

**Try from memory.** Draw a diamond of dependencies. Fail one parent and mark which nodes may still run.

## Day 13

[Single writer and event ordering lesson](../curriculum/day-13/README.md)

**Read.** Read the Business Logic Processor section. Note where input from other threads enters the state owner. [Martin Fowler, The LMAX Architecture](https://martinfowler.com/articles/lmax.html)

**Try from memory.** Sketch two producer threads and one owner. On the sketch, show where order is assigned and where a caller may see the result.

## Day 14

[SPSC ring and visibility lesson](../curriculum/day-14/README.md)

**Read.** Read §17.4.5 on the volatile happens-before rule and use it to reason about publication. [Java 21 Language Specification, happens-before](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.4.5)

**Try from memory.** Name who writes each cursor. Predict what a reader can observe if the producer publishes the cursor before the slot.

## Day 15

[Partitioning and backpressure lesson](../curriculum/day-15/README.md)

**Read.** Read the queuing and rejected-tasks sections. Trace which thread runs work under CallerRunsPolicy. [Java 21 ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html)

**Try from memory.** Fill one shard’s queue. Choose the overload response and predict what the next caller observes.

## Day 16

[JVM diagnostics lesson](../curriculum/day-16/README.md)

**Read.** Find jcmd Thread.print and JFR.start. Read the command descriptions before capturing the lab scenario. [Java 21 jcmd](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jcmd.html)

**Try from memory.** Predict a thread state or allocation signal. Take one recording or dump and point to the evidence that confirms or changes your diagnosis.

## Day 17

[JMH and synthetic decoder latency lesson](../curriculum/day-17/README.md)

**Read.** Read the JMH blackholes sample and the local measurement checklist. Focus on how the benchmark consumes its output. [OpenJDK JMH sample 09](https://github.com/openjdk/jmh/blob/master/jmh-samples/src/main/java/org/openjdk/jmh/samples/JMHSample_09_Blackholes.java) · [TradingLab benchmark checklist](benchmarks/MEASURE.md)

**Try from memory.** State the one change you will measure. Compare baseline and revised decoder on identical fixtures and save the run settings with both results.

## Day 18

[WAL and torn-tail replay lesson](../curriculum/day-18/README.md)

**Read.** Read the WAL overview and compare FileChannel write with force. [PostgreSQL WAL introduction](https://www.postgresql.org/docs/current/wal-intro.html) · [Java 21 FileChannel](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/channels/FileChannel.html)

**Try from memory.** Stop just before the force boundary on paper. Predict which records recovery takes as valid, then exercise a torn final record.

## Day 19

[Snapshots and atomic publication lesson](../curriculum/day-19/README.md)

**Read.** Read the ATOMIC_MOVE option and AtomicMoveNotSupportedException in Files.move. [Java 21 Files](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html)

**Try from memory.** Draw snapshot watermark S and the last three journal sequence numbers. Mark the records replayed after loading S.

## Day 20

[Parallel positional copy lesson](../curriculum/day-20/README.md)

**Read.** Read the positional read/write methods and their returned byte counts. [Java 21 FileChannel](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/channels/FileChannel.html)

**Try from memory.** Split an odd-sized file across workers. Walk a short write and show exactly how the offset and remaining byte count change.

## Day 21

[Backup manifests and verification lesson](../curriculum/day-21/README.md)

**Read.** Read the update and digest calls used for file verification. Use the runbook to locate the manifest fields. [Java 21 MessageDigest](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/security/MessageDigest.html) · [TradingLab storage runbook](runbooks/STORAGE.md)

**Try from memory.** Change one byte in a copy. Predict which check detects it and the destination state after the failure.

## Day 22

[Incremental restore lesson](../curriculum/day-22/README.md)

**Read.** Read the section on flushing changes before commit in SQLite’s article. Describe the same boundary in the lab’s staged restore. [SQLite, Atomic Commit](https://www.sqlite.org/atomiccommit.html)

**Try from memory.** Trace restore with one missing or corrupt chunk. Identify the existing destination and what remains after validation fails.

## Day 23

[Backup DAG and cancellation lesson](../curriculum/day-23/README.md)

**Read.** Read Future.cancel and its interrupt argument. Reuse your Day 12 graph on the backup example. [Java 21 Future](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Future.html)

**Try from memory.** Draw snapshot → copy → verify → publish. Inject a copy failure and explain which tasks stop, finish or stay blocked.

## Day 24

[Maven BOM, runnable JAR and Spring boundary lesson](../curriculum/day-24/README.md)

**Read.** Read Dependency Management and Importing Dependencies. For the HTTP variant, use the Spring REST guide’s controller section. [Maven dependency mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism) · [Spring REST guide](https://spring.io/guides/gs/rest-service/)

**Try from memory.** Draw BOM, core, risk plugin, runtime and runnable JAR. Distinguish the version-selection edge from the runtime dependency. Follow one order ID through the synchronous plugin and the separate consumer PID.

## Day 25

[FIX session, OUCH entry and TCP framing lesson](../curriculum/day-25/README.md)

**Read.** Find FIX message recovery and the OUCH Enter Order and Accepted records. Use the lab’s frame contract when testing split TCP reads. [FIX Trading Community, FIX Session](https://fixtrading.org/standards/fixsession/) · [Nasdaq OUCH specification](https://www.nasdaqtrader.com/content/technicalsupport/specifications/TradingProducts/Ouch5.0.pdf)

**Try from memory.** Sketch a fragmented read and a reconnect. Mark transport sequence, client order identity and the business receipt separately.

## Day 26

[Kafka replay, database transactions and read model lesson](../curriculum/day-26/README.md)

**Read.** Read Kafka’s message delivery semantics, then PostgreSQL’s BEGIN/COMMIT example. For the query task, follow the first plan example. [Kafka design](https://kafka.apache.org/41/design/design/) · [PostgreSQL transactions](https://www.postgresql.org/docs/current/tutorial-transactions.html) · [PostgreSQL EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html)

**Try from memory.** Draw consumer poll → durable inbox/effect → offset commit. Predict what happens when the process stops after the database transaction commits.

## Day 27

[Aeron IPC and backpressure lesson](../curriculum/day-27/README.md)

**Read.** Read the Publication.offer and subscription poll descriptions. Find the backpressure return code. [Aeron Publications and Subscriptions](https://aeron.io/docs/aeron/publications-subscriptions/)

**Try from memory.** Stop polling the synthetic subscriber. Write down the retry and stop conditions, then check ordering when the subscriber drains.

## Day 28

[ITCH gap, OUCH retry and Aeron bridge lesson](../curriculum/day-28/README.md)

**Read.** Read ITCH’s Add Order and Order Executed records. Read MoldUDP64’s sequence and request definitions alongside the synthetic recovery rule. [Nasdaq TotalView-ITCH PDF](https://www.nasdaqtrader.com/content/technicalsupport/specifications/dataproducts/NQTVITCHSpecification_5.0.pdf) · [Nasdaq MoldUDP64 PDF](https://nasdaqtrader.com/content/technicalsupport/specifications/dataproducts/moldudp64.pdf)

**Try from memory.** Remove one sequence from your fixture. Predict the readiness gate, recovery watermark and reservation count after resending the same OUCH identity.

## Day 29

[Primary and replica replay lesson](../curriculum/day-29/README.md)

**Read.** Skim the replicated-log explanation and distinguish a log entry from a committed entry. Map that distinction to the lab’s local replica watermark. [Ongaro and Ousterhout, Raft paper](https://raft.github.io/raft.pdf)

**Try from memory.** Draw primary and replica positions before restart. Mark the first missing record and what a repeated sync must preserve.

## Day 30

[Fencing and leader epochs lesson](../curriculum/day-30/README.md)

**Read.** Read the section Making the lock safe with fencing. Follow the paused-client example. [Martin Kleppmann, How to do distributed locking](https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html)

**Try from memory.** Give an old leader a fresh command ID and an unused sequence after takeover. Predict which check rejects the write.

## Day 31

[Linux and TCP lesson](../curriculum/day-31/README.md)

**Read.** Read the Linux page-cache section and RFC 9293’s TCP overview. [Linux memory concepts](https://docs.kernel.org/admin-guide/mm/concepts.html) · [RFC 9293, TCP](https://www.rfc-editor.org/rfc/rfc9293.html)

**Try from memory.** Explain how a TCP frame crosses multiple reads. Sketch where mapped data and buffered file I/O meet the page cache.

## Day 32

[Distributed failure lab lesson](../curriculum/day-32/README.md)

**Read.** Read the sections on retry identity and late-arriving requests. [Amazon Builders’ Library, Making retries safe with idempotent APIs](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/)

**Try from memory.** Make a three-row table for failure before commit, after commit before reply, and after reply. Predict what each retry may read or write.

## Day 33

[SLIs, SLOs and incident signals lesson](../curriculum/day-33/README.md)

**Read.** Read the Four Golden Signals and Prometheus histogram sections. [Google SRE, Monitoring Distributed Systems](https://sre.google/sre-book/monitoring-distributed-systems/) · [Prometheus metric types](https://prometheus.io/docs/concepts/metric_types/)

**Try from memory.** Choose one symptom from the lab. Name its metric, units and the synthetic observation that justifies an alert.

## Day 34

[Docker packaging and smoke testing lesson](../curriculum/day-34/README.md)

**Read.** Read multi-stage builds and the USER instruction guidance. [Docker build best practices](https://docs.docker.com/build/building/best-practices/)

**Try from memory.** Identify the JAR copied into the runtime image and the container’s effective user. Predict what the smoke request and a clean stop will show.

## Day 35

[Compose profiles and persistence lesson](../curriculum/day-35/README.md)

**Read.** Read profile activation and targeting a service with a profile. [Docker Compose profiles](https://docs.docker.com/compose/how-tos/profiles/)

**Try from memory.** Predict the services launched with no profile and with your chosen profile. Mark the state that should survive a stop and restart.

## Day 36

[Kubernetes probes and state lesson](../curriculum/day-36/README.md)

**Read.** Compare startup, readiness and liveness probes. [Kubernetes probes](https://kubernetes.io/docs/concepts/workloads/pods/probes/)

**Try from memory.** Choose a probe for a slow replay and one for a stuck process. Predict when the Pod can receive traffic.

## Day 37

[Deployment, CI and rollback lesson](../curriculum/day-37/README.md)

**Read.** Read Deployment rollout status and rollback. Compare each with the Maven workflow’s build steps. [Kubernetes Deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/) · [GitHub Actions, Java with Maven](https://docs.github.com/en/actions/tutorials/build-and-test-code/java-with-maven)

**Try from memory.** Predict the difference between a passing build, a successful rollout and a passing smoke request. Name the evidence that would trigger a rollback.

## Day 38

[AWS shape and OpenTofu planning lesson](../curriculum/day-38/README.md)

**Read.** Read plan versus apply and the mock-provider section. Use the local integration runbook for the emulator setup. [OpenTofu plan](https://opentofu.org/docs/cli/commands/plan/) · [OpenTofu test mocking](https://opentofu.org/docs/cli/commands/test/)

**Try from memory.** Mark which success you can observe in the local plan and which claims would require deployment evidence.

## Day 39

[Read-only diagnostics and MCP lesson](../curriculum/day-39/README.md)

**Read.** Read tools/list and tools/call. Map the request schema to the lab’s explicit authorization checks. [MCP specification, Tools](https://modelcontextprotocol.io/specification/2025-11-25/server/tools)

**Try from memory.** Trace an allowed same-tenant read and a denied cross-tenant read. Identify the authorization decision and the audit evidence.

## Day 40

[Agent workflows and evaluation lesson](../curriculum/day-40/README.md)

**Read.** Read Workflows and agents, then Evaluator-optimizer. Use a deterministic diagnostic case as your baseline. [Anthropic, Building Effective Agents](https://www.anthropic.com/research/building-effective-agents)

**Try from memory.** Give the lab diagnosis one incomplete evidence set. Check whether it labels uncertainty and keeps read-only boundaries.

## Day 41

[Integrated recovery and one effect lesson](../curriculum/day-41/README.md)

**Read.** Find etcd lease expiry, creation revision and transaction compare. Revisit Kafka delivery semantics and the local capstone diagrams. [etcd v3.6 API](https://etcd.io/docs/v3.6/learning/api/) · [Kafka design](https://kafka.apache.org/41/design/design/) · [TradingLab capstone companion](learning/CAPSTONE.md)

**Try from memory.** Before running the test, trace the ITCH gap, crash, higher epoch, OUCH retry and Kafka replay. Predict one fill, one settlement, rejection of an old-epoch write and one consumer effect across the replayed records.

## Day 42

[Closed-book system coding lesson](../curriculum/day-42/README.md)

**Read.** Open the applicable API during review after the timer. Check interrupted waits for the queue attempt or positional short I/O for copy. [Java 21 Language Specification, wait sets](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.2) · [Java 21 FileChannel](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/channels/FileChannel.html)

**Try from memory.** Complete the timed attempt first. During review, recreate the smallest counterexample and name the bug the test exposed.

## Day 43

[Cold bank-FX and backend design lesson](../curriculum/day-43/README.md)

**Read.** Use the capacity and failure examples after the timed rounds. Review the lab RFQ-to-hedge trace and service SLO concepts. [TradingLab FX math](glossary/FX_MATH.md) · [Google SRE, Implementing SLOs](https://sre.google/workbook/implementing-slos/)

**Try from memory.** On a blank page during the round, place the state owner and retry boundary. Use one partial hedge and one multi-tenant failure to challenge the two designs.

## Day 44

[Hiring manager and project deep dive lesson](../curriculum/day-44/README.md)

**Read.** Read the behavioral interview guidance and use the local rehearsal brief. [Amazon SDE III interview prep](https://atoz.amazon/en-us/jobs/hiring-process/interview-prep/software-development-engineer-iii) · [TradingLab hiring-manager guide](interviews/HIRING_MANAGER.md)

**Try from memory.** Tell one story about a decision you owned. Tie the outcome to an observed measurement, test or delivery and name the team’s contribution.

## Day 45

[Final oral and demo lesson](../curriculum/day-45/README.md)

**Read.** Review the existing grading brief and the postmortem article’s follow-up guidance in the review window. [TradingLab senior-readiness rubric](interviews/SENIOR_READINESS.md) · [Google SRE, Postmortem Practices](https://sre.google/workbook/postmortem-culture/)

**Try from memory.** Reconstruct one order and one failure from blank paper. Cite the evidence for each observed result and record the smallest remaining retry.

## Course and video shelf

Choose one subsection, one chapter or one short segment tied to the day’s question. Pause the video and draw or explain the next step before the presenter does it. The courses below are optional, and the lab’s cold attempts use the provided TradingLab questions.

| When | Format and focused use | Source |
| --- | --- | --- |
| Days 1–4 | **Beginner video.** Use the Java 17 course’s chapter list for variables, methods, arrays or classes. Use Java 21 in the lab. | [freeCodeCamp, Java Programming for Beginners on YouTube](https://www.youtube.com/watch?v=A74TOX803D0) |
| Days 1–5 | **Tutorial and examples.** Model an immutable value and explain what its constructor validates. Use the Java 21 API for the project’s language and library behavior. | [Dev.java Learn](https://dev.java/learn/) |
| Days 2–4 and 12 | **University course and lecture videos.** Start with data structures, hashing, binary trees or topological sorting. Draw the operations on a concrete input before watching. | [MIT 6.006, Introduction to Algorithms](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-spring-2020/video_galleries/lecture-videos/) |
| Days 5–10 | **Exchange education.** Begin with quote conventions, then watch FX futures pricing and basis. Explain the units and cash direction in one fixture. | [TradingLab FX math](glossary/FX_MATH.md) · [CME FX Futures Pricing and Basis on YouTube](https://www.youtube.com/watch?v=osT6i81ahr8) |
| Days 7–10 | **University finance lecture.** Use the introductory forward contract example to distinguish a quoted price, a future cash flow and the bank’s inventory mark. | [MIT 15.401, Forward and Futures Contracts](https://ocw.mit.edu/courses/15-401-finance-theory-i-fall-2008/pages/video-lectures-and-slides/forward-and-futures-contracts/) |
| Days 11–16 | **Open textbook and engineering case study.** Read the first relevant chapter on threads, locks or condition variables, then connect it to the single-writer diagram. | [Operating Systems: Three Easy Pieces](https://pages.cs.wisc.edu/~remzi/OSTEP/) · [The LMAX Architecture](https://martinfowler.com/articles/lmax.html) |
| Days 16–17 | **Conference video and SDK guide.** Start with one JVM diagnostic, then capture an observation on your own workload. | [Programmer’s Guide to JDK Flight Recorder on YouTube](https://www.youtube.com/watch?v=AgFOJEkBVjg) · [Dev.java, Getting to Know the JVM](https://dev.java/learn/jvm/) |
| Days 18–23 | **Engineering article.** Follow the flush and atomic-publication steps in the SQLite article. Pause at each step and predict what recovery can see. | [SQLite, Atomic Commit](https://www.sqlite.org/atomiccommit.html) |
| Day 24 | **Build tutorial and official reference.** Read the Maven lifecycle and POM sections alongside dependency management. Check your lab’s effective POM and runtime classpath. | [Maven Getting Started](https://maven.apache.org/guides/getting-started/) · [Maven Dependency Mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism) |
| Days 25 and 28 | **Protocol docs and implementation manual.** Compare session resend, market-data sequence and business order identity. Sketch a lost packet or reply. | [QuickFIX/J Session Configuration](https://quickfixj.org/docs/configuration/) · [Nasdaq OUCH overview](https://nasdaqtrader.com/Trader.aspx?id=OUCH) · [Nasdaq TotalView-ITCH PDF](https://www.nasdaqtrader.com/content/technicalsupport/specifications/dataproducts/NQTVITCHSpecification_5.0.pdf) |
| Days 26 and 41 | **Video course.** Use Events, Topics, and Consumers first. Then locate the Kafka partition, offset and business event ID in your own replay trace. | [Confluent Developer, Apache Kafka 101](https://developer.confluent.io/courses/apache-kafka/events/) |
| Days 27–28 | **Transport talks and comparison reference.** Use the Aeron introduction to sketch publisher, Media Driver and subscriber. Compare acknowledgement and loss behavior with Solace’s delivery modes. | [Aeron conference videos](https://aeron.io/docs/aeron/online-resources/) · [Martin Thompson’s Aeron talk on YouTube](https://www.youtube.com/watch?v=tM4YskS94b0) · [Solace message delivery modes](https://docs.solace.com/Get-Started/message-delivery-modes.htm) |
| Days 29–32 and 41 | **University course and direct video.** Start with the first Raft lecture, then draw what a newly elected primary can commit and how the mutation boundary fences a stale epoch. | [MIT 6.5840, Distributed Systems](https://pdos.csail.mit.edu/6.824/) · [MIT Raft lecture on YouTube](https://www.youtube.com/watch?v=64Zp3tzNbpE) |
| Days 33 and 45 | **Open SRE book and workbook.** Choose one SLO alert or postmortem example. Translate it into an alert condition or an evidence-backed timeline from your lab. | [Google SRE, Alerting on SLOs](https://sre.google/workbook/alerting-on-slos/) · [Google SRE, Postmortem Practices](https://sre.google/workbook/postmortem-culture/) |
| Days 34–37 | **Hands-on tutorials and course.** Pick one image, Deployment or rollback chapter. Apply the prediction to the existing synthetic lab. | [Docker Get Started learning path](https://docs.docker.com/learn/paths/get-started-with-docker-containers/) · [Kubernetes Basics](https://kubernetes.io/docs/tutorials/kubernetes-basics/) · [Linux Foundation LFS158](https://training.linuxfoundation.org/training/introduction-to-kubernetes/) |
| Days 38–39 | **Cloud course catalog and local emulator docs.** Use AWS Educate for the cloud model and Moto for the lab’s local evidence. | [AWS Educate](https://aws.amazon.com/education/awseducate/) · [Moto documentation](https://docs.getmoto.org/en/latest/) |
| Days 39–40 | **Video course and workflow article.** Use the LLMOps material on evaluation, then compare one deterministic baseline diagnosis with the evidence in your lab. | [The Full Stack, LLM Bootcamp](https://fullstackdeeplearning.com/llm-bootcamp/) · [Anthropic, Building Effective Agents](https://www.anthropic.com/research/building-effective-agents) |
| Days 42–45 | **Interview guide and test reference.** Use the interview format to rehearse an explanation after scoring the cold attempt. Refer to JUnit’s assertion and parameterized-test sections when reviewing the weakest test. | [Amazon SDE III interview prep](https://atoz.amazon/en-us/jobs/hiring-process/interview-prep/software-development-engineer-iii) · [JUnit 5 User Guide](https://docs.junit.org/5.13.4/user-guide/) |
