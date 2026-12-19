# Capstone and failure defense

## One order across process death and Kafka replay

**Simple picture.** A clerk filed the receipt and lost the call. A replacement retrieves the receipt. The copy desk can deliver it twice, while the downstream ledger files it once by its original identity.

**From first principles.** Admission, durable commit, client acknowledgment and downstream effect occur at distinct boundaries. The primary commits command and receipt under its epoch. The test kills it before the response. The standby replays before listening. The independent publisher can send the committed receipt before the customer retries. The inbox preserves the applied event identity across restarts.

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Primary
    participant E as etcd journal
    participant B as Standby
    participant P as Publisher processes
    participant K as Kafka
    participant I as Day 26 inbox and Day 24 handler
    C->>A: Submit order 7
    A->>E: Fenced commit at sequence 1
    E-->>A: Committed
    Note over C,A: Test kills primary before TCP reply
    B->>E: Win higher epoch and replay
    P->>E: Read committed receipt before client retry
    P->>K: Publish stable event at offset 0
    K->>I: Persist one five-unit effect and invoke handler
    C->>B: Retry order 7
    B-->>C: Return original sequence-1 receipt
    P->>K: New producer sends same event at offset 1
    K->>I: Restart and replay both offsets
    I->>I: Skip both records using durable applied identity
```

The hosted trace recorded a higher epoch, `STATE 1 1 1449980 5 550020 15`, the same `RECEIPT 1 7 110004 5`, and `nextOffset=2 duplicates=2 effects=1 units=5`. Exchange state measures the fill and both balances. Inbox output measures one downstream effect. The run exercises the process-crash and replay contracts of this lab. [Hosted run](https://github.com/thechiranjeevjain/trading-lab/actions/runs/50219839126) · [Combined test logs](https://github.com/thechiranjeevjain/trading-lab/actions/runs/50219839126/job/154884432819)

## Defend the result

In the existing handoff or final viva, draw the boundaries from memory and explain a changed constraint. Which store settles the ambiguity if the publisher dies after its first send? What changes if the inbox crashes after its durable save but before observer output? What test distinguishes fencing from a collision at a used key? What additional assumption matters for loss of the storage authority?

A handoff should cite the exact revision, executed cases, an expected negative control, business balances and one limit of the proof. Distinguish a run you observed from a scenario you can reason about. [Day 41](../../curriculum/day-41/README.md) · [Day 45](../../curriculum/day-45/README.md) · [Observed engineering attempts](../engineering-journal/README.md)
