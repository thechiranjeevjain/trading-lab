# Engine model

Use the [learning diagrams](../learning/README.md) for the exchange, dealer FX, process boundaries, fencing and the worked end-to-end trace.

## Units and separate actors

EUR/USD tick is USD 0.00001 per EUR. Quantity is whole EUR. Use longs, positive price/qty, checked exact add/multiply for exposure. Convert at display boundaries with an explicit convention. Keep the quoting bank's point of view distinct from the client. If a client buys 10 EUR, the bank base delta is −10 and cash delta is +10 × price ticks. The reference marked value assumes zero initial cash and inventory. An actual realized P&L method would close lots per a documented FIFO or average-cost convention.

Venue accepts a limit order only after entry/risk checks. Match resting price and FIFO, reserve cash or base before admission, release the remainder at cancellation, and reconcile fills at actual price. Bank quotes have client identity, size, price, ID and exclusive expiry. Review current venue age, bank credit and inventory before issuing or accepting as the contract requires. Opposing client flow can offset inventory; simulated hedge fills on the venue are independent.

## Ownership and durability design

```mermaid
sequenceDiagram
  participant P as Producers
  participant W as Bounded single writer
  participant J as WAL or etcd commit store
  participant X as Separate publisher
  P->>W: Validated command and stable request ID
  W->>W: Check dedup and risk, compute private next state
  W->>J: Commit command and receipt at sequence N
  J-->>W: Commit confirmed
  W->>W: Record committed receipt in the dedup map
  W-->>P: Durable receipt or prior result
  X->>J: Read committed receipts outside the owner loop
  Note over J,X: File mode opens the stopped gateway journal
  Note over J,X: etcd mode reads a committed prefix
```

The diagram follows a new accepted command. An equivalent retry returns the prior receipt without another commit. The bank RFQ and hedge demo uses balance-delta frames and verifies replay of its inventory projection.

The [Day 41 venue lab](../../curriculum/day-41/README.md) commits the command and its receipt together in a CRC32C frame. It starts from a fixed book and two seeded accounts and accepts full-fill buys against one maker. The owner mutates private book and ledger state, forces the frame, then publishes the receipt to the waiting gateway. A write failure disables the owner and requires recovery before another request can observe its state. Replay deterministically reconstructs the book, balances, and receipt map before the gateway listens. The failpoint test verifies recovery across child-process death using local storage. Power loss, directory-entry durability, and loss of the local disk require separate tests and guarantees.

Keep transport message IDs, command IDs, trade IDs and domain sequence separate. At-least-once delivery plus a durable dedup transaction prevents duplicate business effects within its scope. Each hot partition owns its state. Cross-symbol risk needs a single reservation owner or a proven shared mechanism. A consumer may lag and use snapshots; it does not run on the matching thread.

The [Kafka order replay lab](../runbooks/INTEGRATIONS.md#kafka-order-replay-lab) publishes the stopped Day 41 engine's recovered receipts outside the matching JVM. Each receipt becomes a Day 24 order event using its stable source and command ID. The consumer durably applies an event once, then calls the Day 24 handler for observation. Replaying the retained partition rebuilds the read model without applying an existing order twice.

### Leased primary and fenced standby promotion

The optional [Day 41 failover lab](../runbooks/STORAGE.md#primarystandby-failover-with-etcd) uses two exchange gateway JVMs and one authoritative etcd journal. A candidate claims a lease-backed leader key only when absent and takes its creation revision as the epoch. The standby claims a newer epoch after the key expires or is revoked, replays the ordered commit records into a fresh book and ledger, then listens for client retries. The commit record keys are independent of the leader's lease.

The durable append compares the expected epoch and absence of the next sequence in the same etcd transaction that writes the frame. The former primary may temporarily still have a socket, private book and ledger. Its failed transaction exposes no new receipt and the gateway exits after returning `FENCED`. As in local mode, an uncertain outcome stops service so a later owner can replay it. `STATE` is a diagnostic of that JVM's recovered book. Explain how clients would discover the new listener and recover ambiguous responses in a multi-host design. [etcd transactions and leases](https://etcd.io/docs/v3.6/learning/api/)

The [clustered Kafka replay](../runbooks/INTEGRATIONS.md#day-41-etcd-primary-crash-and-kafka-replay) runs in a separate publisher JVM. A read-only etcd range query takes a snapshot of the committed prefix, and the exporter validates it with the order flow's replay rules before sending any record. The gateway keeps handling orders during export. Event identity follows the journal's stable source ID and original command ID across both leadership epochs and producer processes. The Day 26 inbox applies the event durably once before dispatching the Day 24 handler.

## Failure handling

- Full queue rejects with an explicit backpressure result. An ambiguous timeout requires receipt lookup.
- A short final frame is recoverable in this format. Complete bad CRC/sequence is corruption and stops replay.
- A snapshot needs state from exactly sequence N. Resume at N+1. Restore publishes after validating bytes and manifest.
- Local ack with asynchronous replication can lose acknowledged events. Fence at the resource, with an externally agreed epoch allocator in any distributed design.
- Spring, Kafka, projection databases and model calls stay outside the matching critical path. Operations tools read bounded synthetic evidence and propose next steps for humans.
