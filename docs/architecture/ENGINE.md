# Engine model

## Units and separate actors

EUR/USD tick is USD 0.00001 per EUR. Quantity is whole EUR. Use longs, positive price/qty, checked exact add/multiply for exposure. Convert at display boundaries with an explicit convention. Keep the quoting bank's point of view distinct from the client. If a client buys 10 EUR, the bank base delta is −10 and cash delta is +10 × price ticks. The reference marked value assumes zero initial cash and inventory. An actual realized P&L method would close lots per a documented FIFO or average-cost convention.

Venue accepts a limit order only after entry/risk checks. Match resting price and FIFO, reserve cash or base before admission, release the remainder at cancellation, and reconcile fills at actual price. Bank quotes have client identity, size, price, ID and exclusive expiry. Review current venue age, bank credit and inventory before issuing or accepting as the contract requires. Opposing client flow can offset inventory; simulated hedge fills on the venue are independent.

## Ownership and durability design

```mermaid
sequenceDiagram
  participant P as Producers
  participant W as Bounded single writer
  participant J as Local WAL
  participant D as Downstream observers
  P->>W: Validated command and stable request ID
  W->>W: Check dedup, risk, sequence and next state
  W->>J: Append command/events with sequence and checksum
  J-->>W: Force completed
  W->>W: Apply or reconstruct the committed state
  W-->>P: Durable receipt or prior result
  W-->>D: Publish committed events
```

This is the target design. The reference WAL stores only balance-delta frames. The capstone narrows the scenario to a fresh directory and a fixed valid RFQ/hedge. It demonstrates forced writes and identical replay of that projection. A full engine must commit command IDs, payload and receipt atomically across owners, stop on ambiguous journal failure, recover before serving, and make external publish retryable. A force return binds the local file, with host filesystem/power-loss behavior and containing directory durability outside the reference guarantee.

Keep transport message IDs, command IDs, trade IDs and domain sequence separate. At-least-once delivery plus a durable dedup transaction prevents duplicate business effects within its scope. Each hot partition owns its state. Cross-symbol risk needs a single reservation owner or a proven shared mechanism. A consumer may lag and use snapshots; it does not run on the matching thread.

## Failure handling

- Full queue rejects with an explicit backpressure result. An ambiguous timeout requires receipt lookup.
- A short final frame is recoverable in this format. Complete bad CRC/sequence is corruption and stops replay.
- A snapshot needs state from exactly sequence N. Resume at N+1. Restore publishes after validating bytes and manifest.
- Local ack with asynchronous replication can lose acknowledged events. Fence at the resource, with an externally agreed epoch allocator in any distributed design.
- Spring, Kafka, projection databases and model calls stay outside the matching critical path. Operations tools read bounded synthetic evidence and propose next steps for humans.
