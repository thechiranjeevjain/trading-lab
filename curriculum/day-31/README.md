# Day 31 — Fri 15 Jan 2027 — Linux and networking (2h)

[Day 30](../day-30/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 32](../day-32/README.md)

## Objectives and prerequisite recap

Bring one running process and distinguish a Java thread from its process and file descriptors.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

TCP delivers a stream of bytes. You decide how to know when one message ends.

An application frame sits above TCP. Bytes can arrive in chunks or not at all before timeout. Virtual memory, page faults, TLB and page cache produce different symptoms from a monitor stall.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Understand processes/threads, scheduling, virtual memory, TLB, page faults; inspect with available tools | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Process/thread and memory notes from an owned PID |
| H2 | 08:00–09:00 | fd, mmap/fsync, TCP socket, timeout; optionally strace/perf if WSL supports; viva and commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Line framing, timeout or EOF observation, and fd/VM viva |

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/INTEGRATIONS.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-31). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Ports, readiness and service boundaries](../../docs/learning/PLATFORM.md#from-laptop-to-ready-service). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day31ExerciseTest](../../curriculum/src/test/java/org/tradinglab/connectivity/Day31ExerciseTest.java) before editing [LineProtocol.java](../../connectivity/messaging/src/main/java/org/tradinglab/connectivity/LineProtocol.java) (`org.tradinglab.connectivity.LineProtocol`).
2. **Contract.** Implement LineProtocol.read for newline-terminated printable ASCII, max payload cap and truncated EOF. Inspect bounded localhost behavior.
3. **Example.** ABC newline followed by DEF newline yields two frames at max 3. Missing newline fails.
4. **Hint ladder.** Draw read boundaries that split one message and coalesce two messages.
5. **Common trap.** Using available() as message length gives timing-dependent behavior.
6. **Stretch.** Trace a local blocking read with strace if available, or capture socket state with ss.

```bash
./mvnw -q -Pexercises -Dtest=Day31ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day31ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Compare loopback socket traces with Linux process and fd observations. Save a timeout or EOF trace.

## DSA and viva

**DSA (20 min in H2).** Find shortest path in a grid with obstacles.

**Pattern and evidence.** BFS and visited state. Discuss marking on enqueue.

1. Process vs thread? Follow-up: address space and fd sharing.
2. Page cache vs heap? Follow-up: mmap.
3. TCP vs UDP? Follow-up: deadlines and framing.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Learning mode.** Take one socket or process observation yourself. Compare an agent hypothesis against exit status, endpoint ownership and timeout evidence.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-31): complete linux and networking 2h`.
