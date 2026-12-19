# Coverage and limits

TradingLab is a synthetic Java 21 lab. The [learner build](README.md#run-locally) contains the exercises you implement. The [reference build](reference/README.md) supplies separate implementations. The [validation record](VALIDATION.md) identifies which builds and local integrations were actually run. Your own results belong in the [progress tracker](curriculum/PROGRESS.md).

| Slice | Covered in the local lab | Outside the verified exercise |
|---|---|---|
| Venue and bank | Price-time matching, cancellation, risk reservations, synthetic pricing, RFQ, signed positions and hedge routing. The capstone commits and settles a full-fill order at the resting price. | A complete venue implementation across order types, production instrument conventions, live liquidity and accounting reconciliation. |
| Java and latency | Bounded queues, single-writer ownership, DAG execution, an SPSC ring, JFR diagnosis and matched synthetic decoder benchmarks. | Capacity or tail-latency guarantees for a production workload. Record the specific hardware, JVM and workload for each comparison. |
| Storage and failover | Checksummed journal, snapshot and restore, replica catch-up, and an etcd-backed epoch check in the same transaction as an order write. A separate test fences a live former primary after takeover. | Device loss, independent availability zones, multi-venue recovery guarantees and production backup retention. |
| Connectivity and delivery | Loopback FIX/OUCH, synthetic ITCH gap recovery over Aeron IPC, a separate Maven consumer process, Kafka replay and a durable inbox keyed by business identity. | Venue certification, production multicast recovery, and a general exactly-once guarantee across services. |
| Platform and operations | Docker/Compose, local Kubernetes probes and rollback, monitoring, OpenTofu/Moto and read-only diagnostics. | A live cloud deployment or a complete Kubernetes-hosted trading stack. Runtime claims require observations from the actual environment. |

## What the capstone proves

In the documented [combined reference run](VALIDATION.md#day-41-aeron-to-etcd-failover-and-kafka-replay), the test held new orders during a synthetic ITCH gap, recovered the feed, and stopped the primary after commit and before reply. The higher-epoch standby replayed the committed receipt. The same OUCH identity returned that receipt with one fill and one settlement. Kafka received two records and the durable Day 24 inbox applied one effect. The [separate fencing test](VALIDATION.md#day-41-etcd-election-and-fencing) checks that a former primary with an old epoch cannot commit a new order.

In the [learner capstone](curriculum/day-41/README.md), implement the chosen track, run its test and capture the identities, balances and recovery trace yourself. The [alternative bank track](curriculum/day-41/README.md#assignment-and-acceptance) exercises RFQ, booking, hedge and byte-identical restore in the same blocks. These local results cover the fixture and failure cases exercised by the tests.
