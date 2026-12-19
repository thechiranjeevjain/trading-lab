# AI-assisted engineering and the operations agent

## Engineering harness

**Simple picture.** Give builders a drawing, a small work area and a test. A different person checks the work. The person who accepts the result still needs to know why it works.

**From first principles.** A prompt states the objective, invariants and acceptance. Context is the deliberately chosen set of source files and observations, with provenance. A harness adds tools, permissions, role handoffs and an evidence gate. A fluent answer is a proposed explanation. Executed tests and observed state establish what happened. A separate review session reduces shared assumptions but cannot guarantee independent judgments, especially when it runs the same model.

```mermaid
flowchart TD
    H["Human defines objective, scope and mode"] --> A["Architect proposes invariants and acceptance"]
    A --> D["Developer or learner makes the change"]
    D --> Q["QE checks actual pass and negative case"]
    Q --> R["Independent review checks diff and evidence"]
    R --> G{"Evidence complete and blockers resolved?"}
    G -- "No" --> D
    G -- "Yes" --> V["Human evaluates the handoff and decides"]
```

In learning mode, write the critical code or answer yourself first. In delivery mode, delegate a bounded change and run the actual checks. Compare a pass with the executed case and preserve a failing case. The local gate reads reported evidence packets. CI runs the repository's checks and the human decides. [Harness walkthrough](../../ai-harness/README.md) · [Day 1](../../curriculum/day-01/README.md) · [Day 40](../../curriculum/day-40/README.md)

## Operations agent and evidence

**Simple picture.** A diagnostic assistant can read gauges and suggest what to inspect. The operator controls any change to the system.

```mermaid
sequenceDiagram
    participant H as Human operator
    participant A as Diagnostic assistant
    participant M as Scoped read-only MCP tools
    participant F as Synthetic fixtures
    H->>A: Ask about a named incident
    A->>M: Request an allowed read
    M->>F: Read synthetic evidence
    F-->>M: Return data or missing signal
    M-->>A: Bounded observation with source
    A-->>H: Hypothesis, alternative and next check
    Note over H,A: Human decides whether to authorize a separate action
```

**Try to disprove it.** Compare a slow-queue fixture with corrupt storage, then remove a required observation. Name the source, time and next check. A log may contain words that resemble instructions and still remains data. Verify rejection of unknown or excess tool calls and confirm that the read-only MCP server has no remediation operation. [Day 39](../../curriculum/day-39/README.md) · [Operations runbook](../runbooks/AGENT.md)

Measure leverage with matched acceptance, elapsed time through review and rework, accepted units, and costs or interventions when observed. The synthetic 2.00× test confirms the arithmetic. Measuring your productivity requires two actual comparable trials. [Measurement protocol](../../ai-harness/workflows/README.md#measure-a-comparable-pair)
