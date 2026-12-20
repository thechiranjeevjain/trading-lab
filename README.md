# TradingLab 2.0

**Open the [study index](INDEX.md) to start or resume a lesson.**

A 45-day Java 21 engineering semester using synthetic EUR/USD. The fixed calendar runs 16 December 2026 through 29 January 2027 in Asia/Kolkata, with 114 planned hours. Each lesson pairs a practice contract and its acceptance suite with a scoped AI-assisted engineering activity.

**Begin with [Day 1](curriculum/day-01/README.md), [setup](docs/runbooks/SETUP.md), and the [baseline diagnostic](curriculum/ASSESSMENTS.md#baseline-diagnostic).** Keep `reference/` closed until after an attempt. Open the root `pom.xml` in IntelliJ and edit the practice file linked from the day's lesson.

## Repository layout

The root Maven build compiles the learner source folders. Run lesson commands from the repository root. The daily briefs link to the exact learner source and the shared acceptance suites in `curriculum/src/test/java`.

| Folder | Responsibilities |
|---|---|
| [AI harness](ai-harness/) | Engineering prompts, skills, context, permissions, evaluation and workflow |
| [Common](common/) | Shared market types, the runnable baseline, and concurrency exercises |
| [Exchange](exchange/) | Matching engine, order book, and risk engine |
| [Bank](bank/) | Market data, pricing, RFQ, execution capstone, hedging, and P&L |
| [Connectivity](connectivity/) | FIX, OUCH loopback, ITCH feed recovery, and messaging |
| [Resilience](resilience/) | Journal, snapshots, backup/restore, and replication |
| [Frontend](frontend/) · [Operations agent](operations-agent/) · [Benchmarks](benchmarks/) | Study dashboard, read-only diagnostics, and measurement exercises |
| [Infrastructure](infrastructure/) | Docker and Compose, Kubernetes, AWS lab, and monitoring |
| [Reference](reference/) | Separate Maven build for solutions and optional runnable adapters |
| [Curriculum](curriculum/) and [docs](docs/) | Lesson briefs, acceptance suites, assessments, and runbooks |
| [Scripts](scripts/) and [GitHub workflows](.github/workflows/) | Local launchers and validation |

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

Open the [day-by-day table in the study index](INDEX.md#day-by-day-links) for each lesson's schedule, reading, learner exercise and test, practice, and exit ticket.
