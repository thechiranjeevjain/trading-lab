# Read-only operations assistant

[Engineering harness and runtime agent diagrams](../learning/AI.md).

The deterministic MCP lab is a scoped stdio server. It has no network access or remediation interface. It publishes one synthetic evidence fixture at a time and stops accepting reads after 12 attempts per session. Its only tools are health, depth, lag, checksum and a bounded redacted log. Model input and logs are untrusted data. [MCP tools](https://modelcontextprotocol.io/specification/2025-11-25/server/tools)

```bash
python3 -m unittest discover -s operations-agent -p 'test_*.py'
python3 operations-agent/mcp_lab.py --triage --scenario slow
python3 operations-agent/mcp_lab.py --triage --scenario corrupt
```

For a compatible MCP host, add a stdio server command `python3` with arguments `/absolute/repository/operations-agent/mcp_lab.py --scenario slow`. From that host initialize, enumerate tools, call depth and checksum, and attempt an unknown name to check rejection. The normal response includes a source field for the fixture; a real adapter should include observation window and timestamp and preserve trusted provenance.

Optional Spring AI loopback model client, after the deterministic run. Configure model `qwen2.5:0.5b` or a locally approved equivalent in your local Ollama instance, then run the [Spring AI model recipe](INTEGRATIONS.md#spring-ai-and-local-ollama). Compare its hypothesis and supporting facts against deterministic output. Treat the comparison as a manual assessment. Give it only synthetic values. Keep model access loopback-only and avoid opening an untrusted MCP plugin.

The [engineering harness](../../ai-harness/README.md) helps build and review this system. This runtime assistant only diagnoses synthetic incidents from scoped read tools.

## Operator decision record

1. Preserve the observed command, source, time range and expected baseline.
2. State strongest hypothesis, alternatives and missing evidence. Distinguish degraded queue from corrupt storage.
3. Propose a bounded diagnostic or remediation. Require a human to check target, impact, exact command and rollback before they execute any side effect.
4. A corrupt copy is a restore-validation scenario. Keep the original fixture, inspect checksums and use a clean destination. Never give the model action authority.
