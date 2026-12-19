# Durability, replay and restore

## Commit and acknowledgement

**Simple picture.** Write the sale in the permanent receipt book before telling the buyer it is done. If the call goes quiet, the buyer asks about the same receipt number. Reading the receipt is enough if it already exists.

**From first principles.** Memory changes are visible to the owner, and a successful file write may still reside in the OS cache. The lab couples an admitted command and its result in a checksummed record, then forces the file before replying. The etcd variant writes under one fenced transaction. A lost reply leaves the client uncertain. It says nothing by itself about whether the store committed. On retry, use the original command ID and equivalent payload. A reused ID with a changed payload is a conflict. For a write whose outcome is uncertain, stop serving from the candidate in-memory state and recover from the authoritative prefix.

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Order gateway
    participant J as Commit store
    C->>G: ORDER with stable command ID
    G->>G: Reserve and calculate private next state
    G->>J: Store command and receipt
    J-->>G: Durable commit succeeds
    Note over G,C: Process can die before client learns the result
    C->>G: Retry same ID and payload after recovery
    G-->>C: Return reconstructed original receipt
    Note over G,J: Same committed sequence and one fill
```

| Failure window | What to inspect |
|---|---|
| Before commit | An absent committed record permits a safe attempt after recovery. |
| After commit, before the reply | The record already exists. The restarted owner returns its receipt. |
| Final frame too short | The lab recognizes a torn tail after the last complete record. |
| Complete record has a bad checksum or sequence | Recovery fails closed. Investigate corruption or an invalid history. |

**Try to disprove it.** Kill just after commit and before the reply. Assert one fill, both account balances and unchanged committed record bytes, then retry with changed payload. This fault injects a process death. A filesystem crash, loss of the storage device and multi-member loss require their own cases. [Day 18 WAL](../../curriculum/day-18/README.md) · [Day 41 local recovery](../runbooks/STORAGE.md#venue-crash-and-retry)

## Snapshots and independent backups

**Simple picture.** A snapshot is a photograph of the book at a page number. To catch up, turn to the next page and read the rest. A copy stored in the same cabinet may burn with the original.

```mermaid
flowchart LR
    J["Journal entries 1 through N and later"] --> N["Snapshot of validated state at N"]
    N --> X["Persist manifest and checksum"]
    X --> R["Restore to a clean destination"]
    J --> T["Replay contiguous suffix from N plus 1"]
    R --> T
    T --> V["Compare state, checksum and recovery point"]
```

**From first principles.** A snapshot watermark is valid only if all included state reflects exactly the same sequence. Start suffix replay at `N + 1`. Validate the manifest and each referenced object before publication. An independent copy addresses loss only if it survives the failed storage domain and can actually be restored. Recovery point is the amount of confirmed data loss under a stated failure. Recovery time includes detection, restoration and validation, not just copy speed.

**Try to disprove it.** Remove a required chunk from a disposable copy or corrupt one manifest checksum. Verify the restore rejects it and leaves the previous restored output available. Then restore a clean copy and measure the actual recovery point and elapsed time. [Day 19 snapshots](../../curriculum/day-19/README.md) · [Day 22 incremental restore](../../curriculum/day-22/README.md) · [Storage runbook](../runbooks/STORAGE.md#disposable-failure-cases)
