# Replication, election and fencing

## Election and stale owners

**Simple picture.** A replacement clerk gets a higher-numbered key. The old clerk may still think their key works. The vault checks the current number whenever anyone asks to change the book.

**From first principles.** A heartbeat helps detect liveness. A process pause, delay or lost lease can leave a writer with an outdated view. Election gives a candidate an epoch. Fencing makes the destination compare that epoch in the same transaction as the mutation. The lab's transaction checks the leader revision and checks that the sequence is unused. A separate leadership read followed by a write leaves time for authority to change. [etcd transactions and leases](https://etcd.io/docs/v3.6/learning/api/)

```mermaid
sequenceDiagram
    participant A as Former primary epoch 10
    participant E as etcd authoritative store
    participant B as Replacement epoch 13
    A->>E: Earlier append under epoch 10 succeeds
    Note over A,E: Old lease expires or is revoked
    B->>E: Claim higher epoch and replay history
    A->>E: Try unused sequence 2 under epoch 10
    E-->>A: Reject epoch comparison
    B->>E: Compare epoch 13 and unused sequence 2, then append
    E-->>B: Commit sequence 2
```

**Try to disprove it.** Give the replacement the same node name and keep sequence 2 free. Send a new order to the live former primary. If sequence 2 is occupied, a sequence collision could explain the rejection. The live stale-writer case leaves it free so the fence has to do the work. A separate test kills the primary just after commit and checks promoted recovery. [Day 30 fencing](../../curriculum/day-30/README.md) · [Day 41 etcd lab](../runbooks/STORAGE.md#primarystandby-failover-with-etcd)

## Replication and quorum

**From first principles.** An async replica can have only a prefix while the owner continues. An acknowledgment that waits solely for local commit can be lost from the recovered view if that disk disappears before replication. Measure lag in committed sequence and in time. A separately stored backup has yet another recovery point and recovery time.

```mermaid
flowchart TD
    R["Three-member majority example"] --> Q{"At least two members can agree?"}
    Q -- "Yes" --> C["Majority can commit a valid next entry"]
    Q -- "No" --> W["Wait or reject writes requiring consensus"]
    S["Day 41 example"] --> K["One etcd member and two exchange gateway JVMs"]
    K --> V["Gateway failover while the authority stays up"]
```

Two of three is a majority, and any two majorities intersect. Term and log rules are also necessary for safe replication. The one-member lab demonstrates gateway-process failover with the authority available. Draw a three-member partition to reason separately about quorum loss and decide what clients can observe. [Original Raft paper](https://www.usenix.org/conference/atc14/technical-sessions/presentation/ongaro) · [Day 29 replication](../../curriculum/day-29/README.md) · [Day 32 failure lab](../../curriculum/day-32/README.md)
