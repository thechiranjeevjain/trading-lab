# Native connectivity and decoder lab

The 45-day plan assigns one exercise to each existing block. The local fixture symbol is `LAB`. The two protocol labs use independent fixtures so you can finish any one of them at its scheduled point.

| Block | What you implement | Evidence to keep |
| --- | --- | --- |
| [Day 17 H1 and H2](../../curriculum/day-17/README.md) | Direct ITCH field reads and the comparison with the copying baseline | Matched JMH JSON and one interpretation of p99 and allocations |
| [Day 25 H3](../../curriculum/day-25/README.md) | OUCH entry and full cancel through a loopback gateway | Accept, retry, changed body, cancel and reservation balance |
| [Day 27 H1](../../curriculum/day-27/README.md) | Bounded Aeron IPC offer policy | Backpressure, receiver drain and contiguous IDs |
| [Day 28 H1 and first 10 minutes of H2](../../curriculum/day-28/README.md) | Ordered ITCH apply, gap detection and snapshot installation | Sequence, stale flag and resting size on both recovery paths |

## ITCH feed recovery

Imagine reading numbered pages. If page 3 arrives after page 1, reading it can change the meaning of the story. Mark the view stale until you get pages 2 and 3, or replace the whole view with a trusted copy of the story through page 3.

The fixture uses big-endian ITCH 5.0 payloads for Add Order (`A`, 36 bytes), Order Executed (`E`, 31 bytes) and Order Delete (`D`, 19 bytes). A test harness supplies the sequence separately. This lab models one session and one configured stock locate with an in-memory order map. It models recovery decisions using local replay and snapshots. A venue integration would involve session handling, a transport such as MoldUDP64 and the venue’s recovery services. [Nasdaq TotalView-ITCH 5.0](https://www.nasdaqtrader.com/content/technicalsupport/specifications/dataproducts/NQTVITCHSpecification_5.0.pdf)

```mermaid
sequenceDiagram
    participant F as Synthetic feed
    participant B as ITCH book
    participant R as Local replay
    F->>B: 1 Add 100
    F->>B: 3 Execute 30
    Note over B: Gap. Book still at 1 and stale.
    R->>B: 2 Add another order
    R->>B: 3 Execute 30
    Note over B: Book current at 3. First order has 70.
    R->>B: Repeat 3
    Note over B: Duplicate. No second reduction.
```

On a gap, explain where you would get the missing messages. If their retention window has expired, use a trusted snapshot covering the highest sequence observed, then resume strictly after its watermark. The fixture discards ahead-of-gap payloads and the local replay source sends them again. Check the stale flag before consuming this book for pricing. A malformed expected message leaves the book and committed sequence intact.

## OUCH order entry

The supplied codec accepts a 47-byte OUCH 5.0 `O` with zero optional bytes and a 9-byte `X` with quantity zero for full cancel. The lab restricts the symbol and flags to the fixture values. The gateway uses one request per connection, a two-byte length prefix, ASCII status replies and an in-memory account for this local exercise. It models reservation with an integer cap and has no fills or durable session state. [Nasdaq OUCH 5.0](https://nasdaqtrader.com/content/technicalsupport/specifications/TradingProducts/Ouch5.0.pdf)

Treat `(account, UserRefNum)` as the identity of an Enter in this fixture. Return the stored result for an exact retry, report a conflict for a changed Enter, and reject an unseen reference behind the highest processed Enter. Keep the first limit decision associated with its reference. Full cancel releases the open reservation once. A repeated Enter after cancellation returns the historical Enter decision without reopening the order. Ask which decisions would need durable storage if the connection or process died.

## Aeron IPC

A publication offers bytes and a subscription polls fragments. The exercise runs a pinned Aeron 1.49.2 media driver and two clients in one JVM using an `aeron:ipc` channel and a temporary mapped directory. A positive offer result means the driver accepted the fragment into the publication log. The subscriber can still be behind. A stalled subscriber eventually triggers `BACK_PRESSURED`; polling lets the pending offer succeed. [Aeron publications and subscriptions](https://aeron.io/docs/aeron/publications-subscriptions/)

Use a finite attempt budget and retry only `NOT_CONNECTED`, `BACK_PRESSURED` and `ADMIN_ACTION`. Check interruption before each offer. The supplied test verifies receipt order after backpressure. Think through the difference between retrying a rejected offer and resending after a successful offer with an unknown consumer outcome. The latter needs a separate acknowledgement and deduplication protocol when the application requires that guarantee.

## Run the learner tests

From the TradingLab root with JDK 21. Each targeted exercise starts with an intentional TODO. Implement and rerun one command at a time.

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=ItchDecodeExerciseTest test
.\mvnw.cmd -q -Pexercises -Dtest=OuchOrderEntryExerciseTest test
.\mvnw.cmd -q '-Paeron-ipc,exercises' -Dtest=AeronIpcExerciseTest test
.\mvnw.cmd -q -Pexercises -Dtest=ItchRecoveryExerciseTest test
```

For Bash, replace `.\mvnw.cmd` with `./mvnw`. First-time Aeron and benchmark builds may download their Maven dependencies. The lab traffic stays on the local machine.

## Measure before and after

First verify the two paths return identical data, including unsigned values and unaligned offsets. JMH rotates through 64 synthetic inputs. Both paths read the same four fields and return the same record type. The change removes the temporary 36-byte copy and wrapper. Setup creates the inputs outside the timed operation and JMH consumes the method return.

```powershell
.\mvnw.cmd -q -Pitch-bench -DskipTests clean package
$jar = 'target/trading-lab-1.0.0-SNAPSHOT-itch-bench.jar'
# Before completing the TODO, record the copying baseline with this filter.
java -jar $jar 'ItchDecodeBenchmark.copying' -bm sample -tu ns -t 1 -wi 2 -i 3 -w 1s -r 1s -f 2 -prof gc -rf json -rff target/itch-baseline.json
# After the decode test passes, rerun the build and then compare both methods.
java -jar $jar 'ItchDecodeBenchmark' -bm sample -tu ns -t 1 -wi 2 -i 3 -w 1s -r 1s -f 2 -prof gc -rf json -rff target/itch-latency.json
java -jar $jar 'ItchDecodeBenchmark' -bm thrpt -tu s -t 1 -wi 2 -i 3 -w 1s -r 1s -f 2 -prof gc -rf json -rff target/itch-throughput.json
```

Save the first JSON outside `target` before rebuilding with `clean`. In Bash, use `jar=target/trading-lab-1.0.0-SNAPSHOT-itch-bench.jar` and `java -jar "$jar" …`. From sample mode, extract p50 and p99 in ns/op. From throughput mode, extract ops/s and `gc.alloc.rate.norm` in B/op. Compare methods from the same run so settings and machine conditions are as close as possible. Record the OS, JDK, forks and any workload or CPU power changes. Scheduling jitter and consumer queues can dominate different workloads. This fixture measures decode in one thread with warm data on your machine. [OpenJDK JMH](https://github.com/openjdk/jmh)

After your attempt, the separate [reference project](../../reference/pom.xml) can run all four labs together.

```powershell
.\mvnw.cmd -q -f reference/pom.xml '-Paeron-ipc,exercises' '-Dtest=ItchDecodeExerciseTest,OuchOrderEntryExerciseTest,AeronIpcExerciseTest,ItchRecoveryExerciseTest' test
```

Keep the actual command, a failing observation, the change you made and a passed assertion or matched measurements in your private study evidence. [Local validation results](../../VALIDATION.md#itch-ouch-aeron-and-decoder-benchmark)
