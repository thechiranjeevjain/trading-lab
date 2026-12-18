# Native connectivity and decoder lab

The 45-day plan assigns one exercise to each existing block. The local fixture symbol is `LAB`. The two protocol labs use independent fixtures so you can finish any one of them at its scheduled point.

| Block | What you implement | Evidence to keep |
| --- | --- | --- |
| [Day 17 H1 and H2](../../curriculum/day-17/README.md) | Direct ITCH field reads and the comparison with the copying baseline | Matched JMH JSON and one interpretation of p99 and allocations |
| [Day 25 H3](../../curriculum/day-25/README.md) | OUCH entry and full cancel through a loopback gateway | Accept, retry, changed body, cancel and reservation balance |
| [Day 27 H1](../../curriculum/day-27/README.md) | Bounded Aeron IPC offer policy | Backpressure, receiver drain and contiguous IDs |
| [Day 28 H1 and first 10 minutes of H2](../../curriculum/day-28/README.md) | ITCH recovery and an Aeron IPC bridge to OUCH order entry | Sequence recovery, one unpublished reply and one reservation after retry |
| [Day 41 alternate integration track](../../curriculum/day-41/README.md#local-aeron-itch-gap-and-ouch-retry) | The Aeron bridge connected to file-backed matching and risk settlement | Zero fills at the gap, one durable fill after retry, and identical journal bytes |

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

## Aeron feed to order flow

The local harness runs two Aeron clients and one embedded driver in the test JVM. The source publishes both fixture types on request stream 51 so one poll loop establishes the order in which the book and order gate see them. Status replies travel on stream 52. The fixture turns market-data freshness into an admission input for OUCH. The order reservation and the ITCH book have independent state. Both are in memory.

| Direction | Synthetic application frame in one Aeron fragment |
| --- | --- |
| ITCH request | Byte `F`, 8-byte wire correlation, 8-byte feed sequence, ITCH payload |
| OUCH request | Byte `O`, 8-byte wire correlation, OUCH Enter or full Cancel payload |
| Reply | 8-byte wire correlation followed by the ASCII outcome |

All integers in the envelope use big-endian byte order. The request correlation matches one reply, the ITCH sequence tracks the applied feed prefix, and the OUCH UserRefNum identifies business intent across requests. A reconnected subscriber can see earlier replies still in the publication log. The fixture client waits for the correlation it sent.

```mermaid
sequenceDiagram
    participant C as Synthetic client
    participant A as Aeron IPC
    participant V as ITCH book and OUCH gate
    C->>A: ITCH 1 and 3
    A->>V: Apply 1, detect gap at 3
    C->>A: Enter ref 7
    A->>V: New order while stale
    V-->>C: BOOK_UNAVAILABLE via reply stream
    C->>A: Replay ITCH 2 then 3
    A->>V: Apply through 3
    Note over C,A: Close and detach the reply subscription
    C->>A: Enter ref 7 again
    A->>V: Reserve 400 once
    Note over A,V: Reply publication has no subscriber
    Note over C,A: Reconnect the reply subscription
    C->>A: Retry ref 7 with a new wire correlation
    A->>V: Resolve prior OUCH receipt
    V-->>C: ACCEPTED via reply stream
```

Before the first feed event and during a gap, a new Enter gets the transient `BOOK_UNAVAILABLE` result. It leaves the business reference reusable. Replay restores the book before the first acceptance. When the reply subscriber has detached, the venue still accepts the request and counts the failed reply publication. On reconnect, a second gap makes the book stale again. A known Enter can still return its original receipt, a changed body returns `CONFLICT`, and a full cancel can release the risk while the feed is stale. The test proves one reservation across the retry in this running process. The earlier Day 41 labs cover recovery across process death.

## Day 41 durable order flow over Aeron

The [Day 41 capstone](../../curriculum/day-41/README.md#local-aeron-itch-gap-and-ouch-retry) keeps the Day 28 request and reply frames. The OUCH adapter maps the fixed `LAB` buy fixture and client identifier to Day 41’s seeded EUR/USD book. It hands the original UserRefNum, integer limit price and units to the durable owner. The ITCH book supplies a freshness decision. Day 41’s own resting ask supplies the fill price and liquidity.

```mermaid
sequenceDiagram
    participant C as Synthetic client
    participant A as Aeron request and reply streams
    participant B as ITCH book and OUCH adapter
    participant D as Day 41 durable order owner
    C->>A: Send ITCH sequences 1 and 3
    A->>B: Hold book at 1 and mark it stale
    C->>A: Enter ref 7
    B->>D: Submit ref 7 with new entries blocked
    D-->>C: BOOK_UNAVAILABLE via Aeron
    C->>A: Replay sequences 2 and 3
    A->>B: Restore freshness
    Note over C,A: Detach the reply subscription
    C->>A: Enter ref 7 again
    B->>D: Submit ref 7 with new entries allowed
    D->>D: Match, settle and force one journal frame
    Note over A,D: Reply cannot be published
    D->>D: Close and reopen the order owner from the journal
    Note over C,A: Reconnect replies and send ITCH sequence 5
    A->>B: Mark the book stale again
    C->>A: Retry ref 7 with a new wire correlation
    B->>D: Ask the durable owner to resolve ref 7
    D-->>C: Return the committed receipt via Aeron
```

The owner checks durable history on its writer thread before applying the freshness gate to an unfamiliar command. A stale-book rejection leaves the ID reusable. A retry with a changed supported command field returns a conflict. A retry with the same fields returns the receipt even when new orders are blocked. The durable track accepts full-fill buys. The earlier OUCH lab covers cancels.

The adapter waits within an acknowledgement budget. An expired wait reports an unknown outcome and leaves the caller to retry the same reference. The acceptance test uses two local Aeron clients and one embedded driver in the test JVM. It closes and reopens the Day 41 order owner against the same temporary file journal. After retry, the journal has one receipt with sequence 1, one fill of 5 units at 110004 ticks, and a single settlement of 550,020 cash tick units from buyer to seller. The file bytes before and after retry match.

## Run the learner tests

From the TradingLab root with JDK 21. Each targeted exercise starts with an intentional TODO. Implement and rerun one command at a time.

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=ItchDecodeExerciseTest test
.\mvnw.cmd -q -Pexercises -Dtest=OuchOrderEntryExerciseTest test
.\mvnw.cmd -q '-Paeron-ipc,exercises' -Dtest=AeronIpcExerciseTest test
.\mvnw.cmd -q -Pexercises -Dtest=ItchRecoveryExerciseTest test
.\mvnw.cmd -q '-Paeron-ipc,exercises' -Dtest=AeronVenueFlowExerciseTest test
.\mvnw.cmd -q '-Paeron-ipc,exercises' -Dtest=AeronDurableOrderFlowExerciseTest test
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

After your attempt, the separate [reference project](../../reference/pom.xml) can run the individual lab tests and the integrated flow together.

```powershell
.\mvnw.cmd -q -f reference/pom.xml '-Paeron-ipc,exercises' '-Dtest=ItchDecodeExerciseTest,OuchOrderEntryExerciseTest,AeronIpcExerciseTest,ItchRecoveryExerciseTest,AeronVenueFlowExerciseTest,AeronDurableOrderFlowExerciseTest' test
```

Keep the actual command, a failing observation, the change you made and a passed assertion or matched measurements in your private study evidence. [Local validation results](../../VALIDATION.md#day-41-itch-to-ouch-durable-replay-over-aeron)
