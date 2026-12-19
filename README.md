# TradingLab 2.0

**Open the [study index](INDEX.md) to start or resume a lesson.**

A 45-day Java 21 engineering semester using synthetic EUR/USD. The fixed calendar runs 16 December 2026 through 29 January 2027 in Asia/Kolkata, with 114 planned hours. Each lesson pairs a practice contract and its acceptance suite with a scoped AI-assisted engineering activity.

**Begin with [Day 1](curriculum/day-01/README.md), [setup](docs/runbooks/SETUP.md), and the [baseline diagnostic](curriculum/ASSESSMENTS.md#baseline-diagnostic).** Keep `reference/` closed until after an attempt. Open the root `pom.xml` in IntelliJ and edit the practice file linked from the day's lesson.

| Path | Use |
|---|---|
| [AI engineering harness](ai-harness/README.md) · [Competency catalog](curriculum/COMPETENCIES.json) | Four roles, two study modes, 48 evidence checks and a paired productivity scorecard |
| [Syllabus](curriculum/SYLLABUS.md) · [Semester timetable](curriculum/SEMESTER.md) · [Calendar file](curriculum/calendar.ics) · [Progress](curriculum/PROGRESS.md) | Prerequisite order, daily and hourly schedule, optional calendar import, evidence and scores |
| [Exact DSA questions](curriculum/DSA.md) | Recall questions, Java problem statements, examples and timed-round routing |
| [Assessments](curriculum/ASSESSMENTS.md) · [Skill matrix](curriculum/SKILL_MATRIX.md) · [Senior readiness audit](docs/interviews/SENIOR_READINESS.md) | Diagnostics, mock interviews and senior competency gaps |
| [Concept companions](docs/learning/README.md) · [Chronology](docs/learning/HISTORY.md) · [Engineering journal](docs/engineering-journal/README.md) | Mermaid diagrams, first principles, source-backed history and verified trial notes |
| [Engine model](docs/architecture/ENGINE.md) · [ADR](docs/adr/0001-local-boundaries.md) | Units, ownership, acknowledgements and recovery boundaries |
| [Glossary](docs/glossary/README.md) · [Reading map](docs/READINGS.md) · [Dependency pins](docs/DEPENDENCIES.md) | Domain vocabulary, primary manuals and tool versions |
| [Native connectivity labs](docs/runbooks/NATIVE_CONNECTIVITY.md) | Synthetic ITCH replay, OUCH loopback order entry, Aeron IPC and decoder benchmarking |
| [Platform](docs/runbooks/PLATFORM.md) · [AWS](infrastructure/aws/README.md) | Optional local profiles and separately authorized cloud lab |
| [Validation](VALIDATION.md) · [Scope](SCOPE.md) | Observed checks, limitations and reference coverage |

## Repository layout

The root Maven build compiles the learner source folders. Run lesson commands from the repository root. The daily briefs link to the exact learner source and the shared acceptance suites in `curriculum/src/test/java`.

| Folder | Responsibilities |
|---|---|
| `ai-harness/` | Engineering prompts, skills, context, permissions, evaluation and workflow |
| `common/` | Shared market types, the runnable baseline, and concurrency exercises |
| `exchange/` | Matching engine, order book, and risk engine |
| `bank/` | Market data, pricing, RFQ, execution capstone, hedging, and P&L |
| `connectivity/` | FIX, OUCH loopback, ITCH feed recovery, and messaging |
| `resilience/` | Journal, snapshots, backup/restore, and replication |
| `frontend/` · `operations-agent/` · `benchmarks/` | Study dashboard, read-only diagnostics, and measurement exercises |
| `infrastructure/` | Docker and Compose, Kubernetes, AWS lab, and monitoring |
| `reference/` | Separate Maven build for solutions and optional runnable adapters |

## Study dashboard

Open the local dashboard to log study blocks, mark lessons, and score the [21 senior interview rounds](curriculum/SENIOR_ROUNDS.md). It shows the 45-day roadmap, round status, milestones and XP, and uses [Progress](curriculum/PROGRESS.md) as its single record. It needs only Python 3.10 or later.

```powershell
py -3 scripts/progress_dashboard.py --open
```

In WSL, use `python3 scripts/progress_dashboard.py`, then open `http://127.0.0.1:8765/`. Keep the dashboard process running while you use it. Press Ctrl+C in its terminal to stop it. See the [dashboard guide](frontend/README.md) for logging and scoring.

## Run locally

```bash
./mvnw -B clean verify
java -jar target/trading-lab.jar smoke
./scripts/lesson.sh 01
```

```powershell
.\mvnw.cmd -B clean verify
java -jar target/trading-lab.jar smoke
.\scripts\lesson.ps1 01
```

The first two commands are baseline checks. The third runs Day 1's intentionally failing acceptance suite. The scaffold serves a local health/metrics endpoint with `java -jar target/trading-lab.jar serve`. The root demo displays seeded synthetic prices and identifies itself as a learner scaffold.

## Architecture

```mermaid
flowchart LR
  Data[Synthetic venue ticks] --> Pricing[Bank pricing and RFQ]
  Client[Simulated clients] --> Pricing
  Pricing --> Ledger[Bank fills and inventory]
  Ledger --> Hedge[Simulated hedge order]
  Hedge --> Venue[Venue price-time matching]
  Ledger --> Journal[Local forced journal]
  Venue -. intended committed event path .-> Journal
  Journal --> Restore[Backup and restore]
  Journal -. opt-in adapter .-> Read[Event bus and projection]
  Read --> Ops[Read-only diagnostics]
```

Package boundaries keep the hot path in process. Network, storage/reporting and optional frameworks sit at adapter boundaries. `reference/` covers phase-level algorithms and a small integrated inventory-journal example. Infrastructure recipes expose scaffolding and adapter experiments through opt-in builds.

## Working agreement

Use the contract and tests before asking for hints. Send your approach before coding and your smallest failing trace before requesting a solution. Evidence means an observed execution, measured result, or reviewed design. All data is synthetic and any external outreach or cloud action requires explicit authorization. See [mentor rules](AGENTS.md).

## Daily lessons

| Day | Date and lesson | Acceptance suite |
|---|---|---|
| [01](curriculum/day-01/README.md) | Wed 16 Dec 2026 — Environment & baseline (2h) | `Day01ExerciseTest` |
| [02](curriculum/day-02/README.md) | Thu 17 Dec 2026 — Order book (2h) | `Day02ExerciseTest` |
| [03](curriculum/day-03/README.md) | Fri 18 Dec 2026 — Matching (2h) | `Day03ExerciseTest` |
| [04](curriculum/day-04/README.md) | Sat 19 Dec 2026 — Order lifecycle (4h) | `Day04ExerciseTest` |
| [05](curriculum/day-05/README.md) | Sun 20 Dec 2026 — Pre-trade risk (4h) | `Day05ExerciseTest` |
| [06](curriculum/day-06/README.md) | Mon 21 Dec 2026 — FX market data (2h) | `Day06ExerciseTest` |
| [07](curriculum/day-07/README.md) | Tue 22 Dec 2026 — Pricing engine (2h) | `Day07ExerciseTest` |
| [08](curriculum/day-08/README.md) | Wed 23 Dec 2026 — RFQ and streams (2h) | `Day08ExerciseTest` |
| [09](curriculum/day-09/README.md) | Thu 24 Dec 2026 — Bank execution and P&L (2h) | `Day09ExerciseTest` |
| [10](curriculum/day-10/README.md) | Fri 25 Dec 2026 — Hedging and routing (2h) | `Day10ExerciseTest` |
| [11](curriculum/day-11/README.md) | Sat 26 Dec 2026 — Concurrency primitives (4h) | `Day11ExerciseTest` |
| [12](curriculum/day-12/README.md) | Sun 27 Dec 2026 — DAG scheduler and fairness (4h) | `Day12ExerciseTest` |
| [13](curriculum/day-13/README.md) | Mon 28 Dec 2026 — Single writer engine (2h) | `Day13ExerciseTest` |
| [14](curriculum/day-14/README.md) | Tue 29 Dec 2026 — Ring buffer (2h) | `Day14ExerciseTest` |
| [15](curriculum/day-15/README.md) | Wed 30 Dec 2026 — Partitioning & backpressure (2h) | `Day15ExerciseTest` |
| [16](curriculum/day-16/README.md) | Thu 31 Dec 2026 — JVM diagnostics (2h) | `Day16ExerciseTest` |
| [17](curriculum/day-17/README.md) | Fri 01 Jan 2027 — Benchmarking (2h) | `Day17ExerciseTest` |
| [18](curriculum/day-18/README.md) | Sat 02 Jan 2027 — WAL & durability (4h) | `Day18ExerciseTest` |
| [19](curriculum/day-19/README.md) | Sun 03 Jan 2027 — Snapshots (4h) | `Day19ExerciseTest` |
| [20](curriculum/day-20/README.md) | Mon 04 Jan 2027 — Parallel file copy (2h) | `Day20ExerciseTest` |
| [21](curriculum/day-21/README.md) | Tue 05 Jan 2027 — Backup and checksums (2h) | `Day21ExerciseTest` |
| [22](curriculum/day-22/README.md) | Wed 06 Jan 2027 — Incremental restore (2h) | `Day22ExerciseTest` |
| [23](curriculum/day-23/README.md) | Thu 07 Jan 2027 — Backup scheduler (2h) | `Day23ExerciseTest` |
| [24](curriculum/day-24/README.md) | Fri 08 Jan 2027 — Spring Boot boundary (2h) | `Day24ExerciseTest` |
| [25](curriculum/day-25/README.md) | Sat 09 Jan 2027 — FIX transport (4h) | `Day25ExerciseTest` |
| [26](curriculum/day-26/README.md) | Sun 10 Jan 2027 — Kafka and read model (4h) | `Day26ExerciseTest` |
| [27](curriculum/day-27/README.md) | Mon 11 Jan 2027 — Low-latency transport (2h) | `Day27ExerciseTest` |
| [28](curriculum/day-28/README.md) | Tue 12 Jan 2027 — Market data stream (2h) | `Day28ExerciseTest` |
| [29](curriculum/day-29/README.md) | Wed 13 Jan 2027 — Replication (2h) | `Day29ExerciseTest` |
| [30](curriculum/day-30/README.md) | Thu 14 Jan 2027 — Failover and fencing (2h) | `Day30ExerciseTest` |
| [31](curriculum/day-31/README.md) | Fri 15 Jan 2027 — Linux and networking (2h) | `Day31ExerciseTest` |
| [32](curriculum/day-32/README.md) | Sat 16 Jan 2027 — Distributed failure lab (4h) | `Day32ExerciseTest` |
| [33](curriculum/day-33/README.md) | Sun 17 Jan 2027 — System design & observability (4h) | `Day33ExerciseTest` |
| [34](curriculum/day-34/README.md) | Mon 18 Jan 2027 — Docker (2h) | `Day34ExerciseTest` |
| [35](curriculum/day-35/README.md) | Tue 19 Jan 2027 — Compose (2h) | `Day35ExerciseTest` |
| [36](curriculum/day-36/README.md) | Wed 20 Jan 2027 — Kubernetes (2h) | `Day36ExerciseTest` |
| [37](curriculum/day-37/README.md) | Thu 21 Jan 2027 — K8s deployment & CI (2h) | `Day37ExerciseTest` |
| [38](curriculum/day-38/README.md) | Fri 22 Jan 2027 — AWS and IaC (2h) | `Day38ExerciseTest` |
| [39](curriculum/day-39/README.md) | Sat 23 Jan 2027 — Cloud + agent diagnostics (4h) | `Day39ExerciseTest` |
| [40](curriculum/day-40/README.md) | Sun 24 Jan 2027 — Agentic AI (4h) | `Day40ExerciseTest` |
| [41](curriculum/day-41/README.md) | Mon 25 Jan 2027 — Capstone integration (2h) | `Day41ExerciseTest` |
| [42](curriculum/day-42/README.md) | Tue 26 Jan 2027 — Timed system coding (2h) | `Day42ExerciseTest` |
| [43](curriculum/day-43/README.md) | Wed 27 Jan 2027 — Bank FX and backend HLD (2h) | `Day43ExerciseTest` |
| [44](curriculum/day-44/README.md) | Thu 28 Jan 2027 — Hiring manager and behavioural (2h) | `Day44ExerciseTest` |
| [45](curriculum/day-45/README.md) | Fri 29 Jan 2027 — Final exam and demo (2h) | `Day45ExerciseTest` |
