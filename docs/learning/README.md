# TradingLab concept companions

Use these notes inside the existing reading, lab or viva blocks. Each companion starts with a simple mental model, then identifies where the analogy breaks, which invariant matters, and how to test it. Draw the diagram yourself once before looking at the one in the repo.

| Area | Companion | A question to work through |
|---|---|---|
| Days 1–10 | [Exchange mechanics and bank FX](MARKETS.md) | What must stay conserved when a buy fills at a better price than its limit? |
| Days 11–17 | [Java, concurrency and latency](JVM.md) | What makes a write visible to its reader, and which measurement would expose queueing? |
| Days 18–23 | [Durability, replay and restore](DURABILITY.md) | If the process stops at this line, which bytes and decisions survive? |
| Days 24–28 | [Process boundaries, FIX and Kafka](MESSAGING.md) | Which identity survives a process restart, and where is one effect enforced? |
| Days 29–32 | [Replication, election and fencing](FAILOVER.md) | Who can *commit* the next mutation when two processes believe they lead? |
| Days 31–38 | [Networking, delivery and observability](PLATFORM.md) | What was packaged, started, ready, and finally proven through a smoke request? |
| Days 39–40 | [AI-assisted engineering and the operations agent](AI.md) | If a log suggests a command, whose authority and evidence would justify it? |
| Days 41–45 | [Capstone and failure defense](CAPSTONE.md) | Can you reconstruct one order and rule out a double fill and a duplicate downstream effect? |

## Five questions from first principles

1. **What are the inputs, units and scope?** Write a concrete example and identify the failure model.
2. **What must always hold?** Name the invariant and who owns the state that can establish it.
3. **Where does an outcome become authoritative?** Mark the commit, publication or readiness boundary, and distinguish it from what a caller observed.
4. **What counterexample would fool a weak test?** Make one condition fail while the others still hold. For example, test an old writer on an unused sequence so the epoch check has to do the work.
5. **What evidence settles the question?** Record the command or trace, before and after state, and which conclusion remains open.

Use [the technology and TradingLab chronology](HISTORY.md) to learn why these design patterns appeared. Use [the engineering journal](../engineering-journal/README.md) to keep actual attempts and findings. Open the Mermaid blocks in a Mermaid-capable Markdown preview. [GitHub diagram documentation](https://docs.github.com/en/get-started/writing-on-github/working-with-advanced-formatting/creating-diagrams)
