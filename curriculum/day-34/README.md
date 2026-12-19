# Day 34 — Mon 18 Jan 2027 — Docker (2h)

[Day 33](../day-33/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 35](../day-35/README.md)

## Objectives and prerequisite recap

Build the root learner baseline JAR before starting Docker. Confirm the daemon is available.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

A container packages the app with its runtime. Stop should give admitted work time to finish.

Use multi-stage build, non-root runtime, bound heap and work, and align stop grace with application drain. The baseline serves scaffold health/metrics and records a boot counter on a volume.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 06:30–07:30 | Write multi-stage Dockerfile; non-root runtime, small heap and health checks | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | Non-root image user, base reference and smoke output |
| H2 | 20:45–21:45 | Test graceful stop and practise the ambiguity/delivery story | 00–12 stop and volume check · 12–30 DSA · 30–45 write ambiguity/delivery story · 45–55 viva and commit · 55–60 break | Shutdown evidence plus a private delivery story with constraints and outcome |

Use the [six-story checklist](../SENIOR_ROUNDS.md#story-preparation) for today's private career block.

## Ten-minute reading

Start with [the lab notes](../../docs/runbooks/PLATFORM.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-34). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Packaging, process readiness and release evidence](../../docs/learning/PLATFORM.md#from-laptop-to-ready-service). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day34ExerciseTest](../../curriculum/src/test/java/org/tradinglab/platform/Day34ExerciseTest.java) before editing [Drain.java](../../infrastructure/docker/src/main/java/org/tradinglab/platform/Drain.java) (`org.tradinglab.platform.Drain`).
2. **Contract.** Implement Drain enter, leave, stop and drained. Observe no new admission while existing work can finish. Build the provided Dockerfile and observe stop.
3. **Example.** An active request exists at stop. Readiness drops, then drain succeeds after leave.
4. **Hint ladder.** Separate stop admission, signal, drain and process exit. Identify timeout escalation.
5. **Common trap.** Root in a container expands the damage from writable mounts.
6. **Stretch.** Test restart with a retained named volume and a fresh anonymous volume.

```bash
./mvnw -q -Pexercises -Dtest=Day34ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day34ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Build the image, inspect its configured user and memory, and capture its SIGTERM exit behavior.

## DSA and viva

**DSA (20 min in H2).** Simplify an absolute path lexically.

**Pattern and evidence.** Stack with root boundary. Explain why symlinks require filesystem checks.

1. Why non-root? Follow-up: volume ownership.
2. What is the stop signal? Follow-up: grace period.
3. Where is the heap cap enforced? Follow-up: native memory.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** Delegate an image health-check review and compare the advice with the actual non-root run and JAR smoke result.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-34): complete docker 2h`.
