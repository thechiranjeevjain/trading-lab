# Process boundaries, FIX and Kafka

## Synchronous admission and asynchronous delivery

**Simple picture.** A person at the door checks your ticket while you wait. Another person reads the arrivals record later. A slow reader should not change the admission rule.

**From first principles.** The inline risk provider can reject an order before execution. The Day 24 Maven lab discovers that provider from the runnable JAR's classpath. A separate publisher can read a committed receipt and send it to another JVM. A BOM manages dependency versions. Packaging determines what the classpath contains. A process boundary exists when separate JVMs run and exchange messages over a transport.

```mermaid
flowchart LR
    C["Order request"] --> G["Gateway JVM"]
    G --> P["Synchronous risk decision"]
    P --> E["Matching and durable receipt"]
    E --> X["Separate publisher reads committed receipts"]
    X --> K["Kafka partition"]
    K --> I["Durable consumer inbox"]
    I --> H["Day 24 handler"]
```

The Day 24 plugin trace and Day 41 order flow are distinct lab entry points. In their combined exercise, the publisher reads Day 41 receipts and the inbox invokes the Day 24 handler. Compare the failure behavior of an inline callback, a local queue and a network send. [Maven lab](../../connectivity/messaging/maven-lab/README.md) · [Combined replay](../runbooks/INTEGRATIONS.md#day-41-etcd-primary-crash-and-kafka-replay)

## Maven assembly and process boundaries

**Simple picture.** The BOM is the parts list with approved versions. The runnable POM selects the parts in the assembled box. Running a box in one JVM and another box in a second JVM creates the boundary. A module can be built without becoming part of either runtime.

```mermaid
flowchart LR
    P["Reactor parent builds the listed modules"] --> B["BOM supplies managed versions"]
    P --> R["Runnable module"]
    B -. "Versions selected dependencies" .-> R
    R --> C["Core order types, event and risk interface"]
    R --> T["Runtime library"]
    T --> C
    L["Risk plugin module"] --> C
    L -. "Learner wires runtime dependency" .-> R
    K["Consumer module"] --> C
    R -. "Test scope makes the consumer available to Failsafe" .-> K
    R --> J["Producer JAR runs in JVM 1"]
    K --> Q["Consumer JAR runs in JVM 2"]
    J -- "Versioned event over loopback TCP" --> Q
```

**Try to disprove it.** Package before completing the learner wiring. If the reactor builds the plugin but ServiceLoader finds no provider in the producer, inspect the dependency tree and the final JAR separately. Then compare the accepted trace's PID and thread labels. `SUBMIT` and `SYNC_RISK` share the producer caller. `ASYNC_SEND` uses the publisher thread in that process, and `CONSUME` runs in the other JVM. [Day 24 Maven lab](../../connectivity/messaging/maven-lab/README.md)

## Bytes, messages and effects

**From first principles.** TCP gives an ordered byte stream within a connection. The application defines message framing. A socket write and a business acknowledgment are separate events. UDP preserves datagram boundaries and can expose loss, duplication and reordering. A feed consumer uses sequence numbers to detect gaps and may recover from a snapshot. FIX session sequence state and an order's business ID address different retry questions. [TCP specification](https://www.rfc-editor.org/rfc/rfc9293.html) · [FIX standards](https://fixtrading.org/standards/)

Kafka orders records within a partition. An offset identifies a position there. An order ID identifies business intent. In the bridge, stable source plus original command ID forms the event key. A consumer can replay an old offset or see the same event at a new offset. Kafka producer idempotence has a session scope. The inbox enforces the local business effect across separate publisher runs. [Kafka producer API](https://kafka.apache.org/41/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html)

```mermaid
sequenceDiagram
    participant P as Publisher runs 1 and 2
    participant K as Kafka partition
    participant I as Durable inbox
    participant H as Day 24 handler
    P->>K: Stable business key at offset 0
    K->>I: First delivery
    I->>I: Persist one effect
    I->>H: Dispatch first event
    P->>K: Same key and payload at offset 1
    K->>I: Replay offsets 0 and 1 after restart
    I->>I: Recover key and suppress both replayed records
```

**Try to disprove it.** Publish the key twice, then propose changed content under the same key in an isolated fixture. Equal payload should cause no additional durable work. Changed payload should conflict. Inspect offsets and destination bytes. The post-save crash fixture shows that the effect can survive even if the handler's console line was lost. [Day 25 FIX](../../curriculum/day-25/README.md) · [Day 26 Kafka](../../curriculum/day-26/README.md) · [Day 27 transport](../../curriculum/day-27/README.md)
