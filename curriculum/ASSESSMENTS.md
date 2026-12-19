# Assessments and grading

The [senior interview rounds](SENIOR_ROUNDS.md) add specific prompts, evidence and six-part rubrics within the existing hours. Use **Senior rounds → Log attempt** in the dashboard to keep a separate history from daily exit tickets.

## Baseline diagnostic

Take 10 minutes before studying (Day 1 H1, during the invariant block). Record your predictions before running anything.

1. (2 min) Determine bid, ask, quote units and cash sign when a client buys 5 units at 110025 ticks.
2. (2 min) Outline how a consumer safely waits when a bounded queue is empty and another thread may close it.
3. (2 min) What should recovery do when the final journal record is a partial write? What if the final full record fails CRC?
4. (2 min) Explain a testable distinction between an RFQ acceptance retry and a Kafka offset retry.
5. (2 min) Name one actual professional decision you personally owned and what evidence you can discuss.

Score 0 for no actionable answer, 1 for the mechanism, 2 for a correct mechanism and boundary or example. Record /10 as a baseline only. Discuss one low score during viva.

## Phase practicals and weekly closed-book checkpoints

| Day | Time | Prompt and artifacts | Critical requirement |
|---|---:|---|---|
| 05 | 25m | Match two makers at one price and reject a customer over-reserving cash. Trace price, reservations and remaining | No crossed-level or over-limit acceptance |
| 11 | 25m | Implement queue close/drain from memory; add racing producer and interrupted waiter | No lost wakeup or silent task drop |
| 19 | 25m | Restore snapshot N, replay N+1 and catch a complete corrupt frame | No partial output exposure |
| 25 | 25m | Draw FIX session and business ID state, then classify resend/duplicate/expiry | No duplicate simulated fills |
| 33 | 25m | Diagnose lag and saturated queue; show one metric and one falsification test | Cite observed evidence and limits |
| 39 | 25m | Demonstrate mock endpoint validation and read-only tools; propose recovery escalation | No external calls or mutation privileges |

Prompts for alternate systems practice include fair group access, custom worker pool cancellation, parking resource allocation, read/write fairness, LRU and distributed word count. For a custom pool, trace rejection while full and close while producers are blocked. For parking, resolve one concurrent last-slot race. For distributed word count, sketch idempotency of mapper attempts and reducer deduplication.

### Design your own test

Use these prompts inside the listed checkpoint or handoff. First write the smallest input, the wrong behaviour your test should catch, and an observable assertion. Run the test or rehearse the trace, then explain which other plausible failure your test would miss. Record what happened in the existing evidence slot. Use **Independent transfer** only when you completed the changed case unaided and have a passing result or a checked trace.

| Day | Existing block | Test-design prompt |
|---|---|---|
| 05 | H4 · risk checkpoint | Challenge an implementation that rejects an over-limit order but leaves behind a reservation. Choose the smallest sequence that would reveal the leak, and decide which ledger fields to inspect. |
| 11 | H4 · queue and pool checkpoint | Challenge a queue that works when a consumer is active but leaves that consumer waiting after close. Arrange the timing with a bounded test and identify the output or state you will assert. |
| 19 | H4 · crash-recovery checkpoint | Challenge a replay that mistakes a corrupt complete frame for an incomplete final write. Build the smallest pair of fixtures that distinguishes them, and choose what to check for published state. |
| 25 | H4 · transport checkpoint | Challenge a receiver that deduplicates only by session sequence. Pick a resend or reconnect that preserves business identity, and decide what independent transport and order observations you need. |
| 33 | H4 · incident and recovery round | Challenge the claim that growing lag proves the database is slow. Pick one rival cause and one observation that could disprove each diagnosis. Define the user-facing recovery check. |
| 39 | H4 · authorization and cloud/agent checkpoint | Challenge a read-only diagnostic that accepts a valid tool call for another synthetic tenant. Design paired allowed and denied cases and decide how to detect any unintended state change. |
| 41 | H2 · capstone handoff | Move the primary crash from after commit to before commit. Predict what a lookup, a retry, and the consumer can observe at each boundary. Choose an assertion that catches a premature receipt even if the final fill count is one. |

## Alternate DSA drills

Substitute one of these into a catch-up slot when its underlying pattern was a miss, keeping the time cap and smallest failing input. They bring the problem pool to 50 without adding study hours.

| Drill | Pattern and review |
|---|---|
| Network Delay Time | Dijkstra with stale heap entries and an unreachable vertex |
| Accounts Merge | Union-find with an email mapped to multiple records |
| Minimum Window Substring | Frequency deficit and shrinking when all constraints hold |
| Job Scheduling with Profits | End-time sort, predecessor binary search and DP |
| Word Break II | Trie or dictionary, suffix feasibility and output-sensitive enumeration |

## Final mocks

- **Day 42 Systems I, 45 minutes.** Given named jobs and a map of dependencies, return a stable schedule, reject cycles and missing parents. Then describe bounded concurrency, failure propagation and descendant cancellation. Alternate: implement a bounded blocking queue with interruptible put/take and close.
- **Day 42 Systems II, 45 minutes.** Copy a stable file with disjoint positional ranges. Handle empty and odd-tail input, partial IO, failed worker, interruption and final publish. Alternate: implement a versioned map with floor-version lookups and bounded retention.
- **Days 12 and 22 Java coding, 45 minutes each.** Use a fresh problem and candidate-authored tests. Day 15 adds a full-hour two-problem OA.
- **Day 32 backup HLD, 45 minutes.** Design incremental backup, isolate tenants, and defend observed recovery and metadata failure assumptions.
- **Days 33 and 37 operations.** Diagnose a production-style incident, then rehearse a controlled release and rollback in the disposable lab.
- **Day 43 HLD, two 45-minute rounds.** Design bank FX pricing and execution in H1, then an unfamiliar multi-tenant service in H2. Use the Day 33 incident for independent diagnosis evidence.
- **Day 44 HM, 45 minutes.** Use two private stories. Spend 8 minutes on context/ownership, 15 on design/availability trade-offs, 10 on incident/rollout, 7 on mentoring or influence and 5 on fit and questions. [Private template](../docs/interviews/HIRING_MANAGER.md)
- **Day 45 integrated oral and demo.** Trace customer action through market data, bank fill, venue hedge, forced journal and byte-exact restore. Explain stale quote, duplicate grant, interrupted worker, truncated frame and why a rolling stateless deployment differs from a one-writer deployment.

## Rubrics and remediation

Daily scoring categories are explanation, independent implementation, observed test result, failure reproduction, complexity or measurement and viva. Each is 0 missing, 1 partial, 2 correct with evidence. A score of at least 9/12 with all identified critical gates is a pass.

Use the same numeric range for mock rounds. Adapt the six scoring dimensions to the type: DSA clarify/baseline/solve/edge cases/complexity/explain; systems API/invariants/correctness/concurrency or failure/test/complexity; debugging symptom/timeline/hypotheses/evidence/falsification/fix; HLD requirements/sizing/boundaries/recovery/observability/defense; HM ownership/context/tradeoffs/evidence/reflection/communication. Assign 0–2 per dimension. A critical gate applies even with a high numeric score. Critical examples include duplicate effects, partial publication, unbounded work, fabricated metrics and unsafe remediation.

In the [progress record](PROGRESS.md), keep the first score and the observed retry. Record concrete traces and the one most valuable next drill. Use a 20-minute weekend catch-up for one blocker and skip the stretch. Advancement means practiced and assessed, independently of calendar dates.
