# Java, concurrency and latency

## Ownership and visibility

**Simple picture.** One clerk updates a shared book. Other people hand over requests through a tray. A single clerk avoids two edits happening at once, but the tray still needs a rule that lets the clerk see a fully written request.

**From first principles.** Atomicity decides whether a step can be observed halfway through. Visibility decides which writes a different thread can rely on. Ordering decides which earlier actions are guaranteed to precede a read. A monitor unlock followed by a lock on the same monitor, or a volatile write followed by a read of that variable, can supply a happens-before edge. A volatile counter still has separate read, add and write steps in `counter++`. A CAS can protect a transition on one atomic value. A multi-field risk invariant still needs a shared owner or a protocol that treats the fields as one state change. [Java memory model](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.4.5)

```mermaid
flowchart LR
    P["Producer fills request fields"] --> H["Publish through queue or release index"]
    H --> A["Owner takes request or acquires index"]
    A --> B["Single owner mutates book and ledger"]
    B --> R["Complete receipt through the result handoff"]
    B --> S["Observers receive a safe snapshot"]
```

For an SPSC ring, one thread advances the producer index and one advances the consumer index. Payload publication must precede the cursor that exposes it. Reusing a slot requires proof the consumer has released it. Check empty, full, wraparound, interruption and whether a second producer is permitted by the contract. Single-writer ownership removes concurrent mutation in that partition. It leaves ordering across partitions and visibility to readers as separate design obligations. [Day 11 primitives](../../curriculum/day-11/README.md) · [Day 13 single writer](../../curriculum/day-13/README.md) · [Day 14 ring](../../curriculum/day-14/README.md)

## Queueing and latency

**Simple picture.** A fast cashier can still make customers wait behind a long line. Measuring only the scan leaves the line invisible.

**From first principles.** An order's elapsed time includes queueing, service and any awaited I/O. Compare operations measured at the same completion boundary. Sending 12,000 orders per second to a worker that completes 10,000 per second creates roughly 2,000 additional waiting orders per second while that imbalance lasts. A bounded queue forces a choice between slowing the producer, rejecting explicitly, or accepting loss where business semantics allow it. Virtual threads can change the cost of blocked concurrency. They cannot increase the CPU available to a saturated owner or remove a storage round trip.

```mermaid
flowchart LR
    I["Request arrives"] --> Q["Queue wait"]
    Q --> C["Decode, validate and match"]
    C --> D["Await durable commit if required"]
    D --> A["Complete receipt"]
    Q -. "Measure queue depth and wait" .-> T["Tail latency evidence"]
    C -. "Measure service, allocation and CPU" .-> T
    D -. "Measure commit time" .-> T
```

**Try to disprove it.** Measure throughput and p50/p99 with the same JDK, hardware, forks, warm-up, heap, workload and completion boundary. Save the offered load and rejection rate. If p99 rises, check queue waiting and JFR evidence before blaming GC or false sharing. A single-in-flight JMH smoke test tells you whether the benchmark path runs. An independent loaded arrival pattern is needed to characterize queues and tail behavior. [Measurement recipe](../benchmarks/MEASURE.md) · [Day 16 JFR](../../curriculum/day-16/README.md) · [Day 17 JMH](../../curriculum/day-17/README.md)
