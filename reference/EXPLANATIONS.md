# Reference walkthrough and review cues

Read the row after grading that day. Open the paired class by taking the learner file path and prepending `reference/`.

| Day | Why the reference works and where to press on it |
|---|---|
| 01 | Record constructors call central guards, then check positive ticks × units for representability. Scale at system boundaries. |
| 02 | Side-specific tree comparators select the best level; the queue records insertion order; immutable copies guard the boundary. |
| 03 | Head-maker reduction preserves FIFO and matches while the best contra price satisfies the limit. Each quantity appears on both sides exactly once. |
| 04 | Active IDs map to side/price, leaving a bounded-to-level scan for removal. Historical IDs survive a complete cancellation. |
| 05 | Available = settled minus outstanding reservations per side. Limits are checked before admitting additional exposure, and fill reconciliation uses actual prices. |
| 06 | Latest source events remain monotonic. Aggregate only age-eligible, nonfuture ticks. Reject crossed result. |
| 07 | Use the existing bid/ask to embed midpoint rounding; widen each edge and translate both by signed skew. |
| 08 | Compare client identity before consuming. Check exclusive expiry. Accepted IDs disappear from the in-memory live set. |
| 09 | Convert client trade into signed bank deltas. Check proposal and stable ID before replacing position. Cash plus marked inventory gives total marked value. |
| 10 | Best eligible price and lexical tie break precede size cap. Reconcile only after reports. |
| 11 | One lock guards capacity, closure and conditions. Close wakes both classes of waiters. FutureTask separates task failure from worker interruption. |
| 12 | Validate full graph up front. Coordinator consumes completions, then schedules ready children or blocks descendants of failures. |
| 13 | Bounded single-thread executor holds ownership. Owner allocates sequence after admission. |
| 14 | Volatile cursor publication makes the slot visible. Reclamation happens only after consumer clears it. |
| 15 | Atomic reservation holds admission budget before partition enqueue. Completion/rejection paths release once. |
| 16 | Checked units convert raw observations into investigation hypotheses. Actual JFR is additional evidence. |
| 17 | Nearest-rank uses ascending ordered samples without modifying the caller array. Rate denominator is elapsed seconds. |
| 18 | CRC plus sequence detects corrupt full frames, and partial tail truncation preserves preceding frames. Append returns after force. |
| 19 | Synchronized version index protects retention; snapshots themselves are immutable. Only apply events strictly after the checkpoint. |
| 20 | Workers take disjoint positional slices; positional loops track short operations without sharing a cursor. Stage output until verification. |
| 21 | SHA-256 and exact length identify content. Existing data is verified before reuse; repeated manifest entries reference one chunk file. |
| 22 | Verified ordered bytes go to a staged file. Atomic move occurs only after every checksum and total matches. |
| 23 | Publish depends on verify → copy → snapshot. Failed ancestors block both verification and publication. |
| 24 | A bounded owner accepts validated requests; cache ties retry key and payload to result. Process-local idempotency cannot survive restart. |
| 25 | Transport sequence moves only in order; business action IDs detect reuse independently. A real loopback test also runs QuickFIX/J. |
| 26 | Physical offset and logical event ID are separate. Duplicate business operations advance offset without reapplying state. |
| 27 | Pair timestamps with immutable IDs and same monotonic clock. Disruptor JMH run measures one outstanding handoff with final receipt. |
| 28 | Drop history beyond the fixed window. Cursor older than the available suffix resyncs using the latest full update. |
| 29 | Check the prefix before appending anything. Report the secondary watermark after force. |
| 30 | Epoch and data update share one atomic boundary. Receipt keys survive promotion in the reference object. |
| 31 | Newline is a framing boundary in a byte stream. Cap bytes; premature EOF or unexpected character is a failure. |
| 32 | Measure recovery from the fault to validated service and loss against acknowledged watermark. Both goals must hold. |
| 33 | Encode counters and gauges explicitly. State sample units in the metric suffix and avoid user IDs as labels. |
| 34 | Stop closes admission but drains in-flight work before claiming done. |
| 35 | Sum only services explicitly enabled. Reject malformed resources and memory oversubscription. |
| 36 | Ready needs owner, replay/disk state and no drain. Liveness represents owner progress. |
| 37 | Ready, settled revision completes. Deadline and outstanding readiness issue calls for operator-reviewed rollback. |
| 38 | Allow only literal loopback mock base URL. Plan allowlist and explicit approval are separate from URL validation. |
| 39 | Capability list is hardwired to reads. Arguments, result length and per-session calls are bounded. |
| 40 | Trusted evidence is parsed into a prioritized hypothesis. Unknown inputs produce an explicit request for more evidence. |
| 41 | Persist and replay inventory deltas from client action plus hedge. Chunks reconstruct exactly the committed journal. |
| 42 | Independent timed implementation is assessed before checking the matching algorithm from the earlier labs. |
| 43 | Capacity multiplication is exact and overflow checked. Diagnosis prioritization is a synthetic triage rule, not ground truth. |
| 44 | Field checklist detects missing entries. Only a mock interviewer and actual records can verify substance. |
| 45 | Round evidence, safety and minimum score are all required. Complete only when you have observed the evidence at the stated boundary. |
