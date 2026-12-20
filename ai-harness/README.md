# TradingLab 2.0

Build and defend one financial systems project. Your engineering harness helps plan, implement, test and review changes to TradingLab. The runtime agent under [operations-agent](../docs/runbooks/AGENT.md) consumes synthetic telemetry and proposes read-only incident diagnoses. Build and assess both.

Start with [Day 1](../curriculum/day-01/README.md) and the [two study modes and handoff](workflows/README.md). Open the day's learner brief, choose a mode and generate one role prompt from the repository root.

```powershell
py -3 ai-harness/harness.py brief 01 architect --mode learning
py -3 ai-harness/harness.py eval
```

Give the prompt to Codex in your existing session or a separate session for review. Record real artifacts between roles. In learning mode, write the invariant, critical code and cold interview answer yourself before asking for critique. In delivery mode, delegate a bounded change after fixing the acceptance contract. Re-run its checks and explain the solution unaided. The runner assembles prompts and checks evidence packets locally. You choose the model and operate the sessions.

| Step | Evidence |
|---|---|
| [Architect](agents/architect.md) | Scope, invariants, acceptance, failure cases and trade-offs |
| [Developer](agents/developer.md) | Scoped change and the command and result of its checks |
| [QE](agents/qe.md) | Independent tests, negative case and observed results |
| [Reviewer](agents/reviewer.md) | Findings with source evidence and a disposition |
| Human | Accept or revise against the observed result |

A failed check or open blocker sends work back for revision and another run. A passing gate is ready for human review. It does not publish, deploy or mark a learner assessed.

Use the [context guide](context/README.md) and [permission guide](permissions/README.md) when setting up a task. Open the [context packet skill](skills/tradinglab-context-packet/SKILL.md) to prepare the handoff and the [evidence review skill](skills/tradinglab-evidence-review/SKILL.md) to review the result.

## How the platform fits together

```mermaid
flowchart LR
    H["Human and four engineering roles"] --> V["Git diff and CI verification"]
    V --> E["Exchange and Java order flow"]
    V --> B["Bank FX and inventory"]
    M["Synthetic market data"] --> E
    M --> B
    E --> R["WAL, snapshots and etcd failover"]
    R --> K["Kafka and Day 24 consumer"]
    B --> O["Lab telemetry"]
    K --> O
    O --> A["Read-only MCP operations agent"]
    A --> I["Human incident decision"]
```

The exchange and bank flows use local Docker, Kubernetes and mock AWS exercises from the same repository. The incident agent surfaces evidence while release and recovery decisions stay with a human.

## Course plan

| Days | Platform work | Harness practice |
|---|---|---|
| 1–5 | Order book, matching, order lifecycle and risk | Context, AGENTS.md, prompts and invariant-focused feedback |
| 6–10 | FX pricing, RFQ, execution and hedging | Contract decomposition, generated edge cases and test review |
| 11–17 | Java concurrency, JVM and low latency | Independent review, JMH/JFR and evaluation fixtures |
| 18–23 | WAL, snapshots, backup and restore | Handoffs, provenance, failure tests and recovery evidence |
| 24–28 | Spring, FIX, Kafka and transport | API contracts, tool boundaries and integration tests |
| 29–33 | Replication, fencing and observability | Diagnose from evidence and test recovery assumptions |
| 34–38 | Docker, Kubernetes, CI and AWS | Readiness, scoped automation and infrastructure review |
| 39–40 | Read-only operations agent | MCP, safe structured outputs and diagnostic evaluation |
| 41–45 | Capstone and interviews | Four-role delivery, independent defense and closed-book assessment |

Every activity uses a named existing hour. The timetable, senior round timeboxes and 114-hour budget govern the plan. Treat the suggested mix of 40% independent engineering, 25% AI-assisted delivery, 20% theory and architecture, and 15% DSA and interview practice as a guide when choosing variants inside those hours.

## Proficiency targets

| Priority | Advanced target | Intermediate target |
|---|---|---|
| P0 | Java/JVM, concurrency, distributed systems, orchestration, context/harness design, trading systems, architecture, performance and test quality | |
| P1 | Spring REST/gRPC concepts, Kafka, databases and persistence | TCP/UDP/FIX, Linux, cloud, observability, Python/AI APIs, security and risk controls |
| P2 | | IaC, CI/CD and deployment |

Use the 48-item [competency catalog](../curriculum/COMPETENCIES.json) in the [dashboard](../frontend/README.md). Every item has a day anchor and an observable acceptance task. Record an implementation, a failure you debugged and an explanation you can defend. Plans, generated artifacts and watched tutorials do not demonstrate mastery.

## Tools in the same project

Use Codex for the four roles. GitHub Copilot is optional IDE assistance in delivery mode. The baseline uses Java 21, Maven Wrapper, Git, JUnit and the existing process integration tests. Use existing JMH/JFR, Docker Compose and GitHub Actions paths. The infrastructure recipes cover kind, mock AWS and OpenTofu. Days 39–40 use deterministic Python MCP and optional Spring AI with local Ollama. The Kafka and etcd profile runs on loopback. Testcontainers and jqwik are optional ways to reproduce an existing integration fixture or property once you understand its invariant. Spring REST plus Jetcd's gRPC traffic offer concrete contracts to compare. Compare model usage only when the client exposes actual latency and token counts.

For trading interviews, defend price-time, risk, FX and low-latency paths. For distributed infrastructure interviews, defend correctness, replication, storage and recovery. For AI-assisted delivery, show prompt scope, actual test evidence and your independent review. Present these as TradingLab work. The target positioning is **AI-native financial systems engineer**. A competency entry records demonstrated work within this course and is narrower than a claim of advanced professional mastery.

For diagnosis and interview practice, use the [first-principles companions](../docs/learning/README.md) and keep material experiments in the [engineering journal](../docs/engineering-journal/README.md).

## Productivity trial

Use [the measurement protocol](workflows/README.md#measure-a-comparable-pair) to compare matched tasks. The dashboard logs baseline and AI-assisted trials, then computes the ratio using accepted units per elapsed hour. The 2× figure is a target. The dashboard labels self-entered evidence as reported and keeps trial minutes separate from the study total so the same session is counted once.
