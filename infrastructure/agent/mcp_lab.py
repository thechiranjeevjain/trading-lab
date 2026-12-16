"""Bounded synthetic evidence server using MCP JSON-RPC over stdio."""
import argparse
import json
import sys

VERSION = "2025-11-25"
MAX_LINE = 8192
MAX_CALLS = 12
DESCRIPTIONS = {
    "health": "Read a synthetic lab health observation",
    "depth": "Read one lab queue depth sample",
    "lag": "Read the synthetic consumer offset lag",
    "checksum": "Read the synthetic journal checksum status",
    "last_log": "Read a single bounded redacted fixture log",
}
SCENARIOS = {
    "normal": {"health": True, "depth": 3, "lag": 7, "checksum": True, "last_log": "lab ready"},
    "slow": {"health": True, "depth": 81, "lag": 70, "checksum": True, "last_log": "lab queue delayed"},
    "corrupt": {"health": False, "depth": 0, "lag": 0, "checksum": False, "last_log": "journal verify failed"},
}

def triage(evidence):
    checks = {key: evidence[key] for key in ("checksum", "depth", "lag") if key in evidence}
    if checks.get("checksum") is False:
        return {"hypothesis": "storage integrity", "evidence": checks, "approvalRequired": True}
    if checks.get("checksum") is not True or any(
        type(checks.get(key)) is not int or checks[key] < 0 for key in ("depth", "lag")
    ):
        return {"hypothesis": "insufficient evidence", "evidence": checks, "approvalRequired": False}
    cause = "queue backpressure" if checks["depth"] >= 64 else "consumer lag" if checks["lag"] >= 100 else "no signal"
    return {"hypothesis": cause, "evidence": checks, "approvalRequired": False}

def error(request_id, code, message):
    return {"jsonrpc": "2.0", "id": request_id, "error": {"code": code, "message": message}}

class Server:
    def __init__(self, evidence):
        self.evidence = dict(evidence)
        self.calls = MAX_CALLS
        self.phase = "new"

    def dispatch(self, request):
        if not isinstance(request, dict) or request.get("jsonrpc") != "2.0" or not isinstance(request.get("method"), str):
            return error(None, -32600, "Invalid request")
        method = request["method"]
        request_id = request.get("id")
        if "id" not in request:
            if method == "notifications/initialized" and self.phase == "initializing":
                self.phase = "ready"
            return None
        if type(request_id) not in (int, str):
            return error(None, -32600, "Invalid request ID")
        params = request.get("params", {})
        if not isinstance(params, dict):
            return error(request_id, -32602, "Invalid parameters")
        if method == "initialize" and self.phase == "new":
            self.phase = "initializing"
            result = {"protocolVersion": VERSION, "capabilities": {"tools": {"listChanged": False}},
                      "serverInfo": {"name": "tradinglab-readonly", "version": "1.0.0"}}
        elif method == "ping":
            result = {}
        elif self.phase != "ready":
            return error(request_id, -32002, "Server initialization incomplete")
        elif method == "tools/list":
            result = {"tools": [{"name": name, "description": description,
                                 "inputSchema": {"type": "object", "properties": {}, "additionalProperties": False},
                                 "annotations": {"readOnlyHint": True, "openWorldHint": False}}
                                for name, description in DESCRIPTIONS.items()]}
        elif method == "tools/call":
            if self.calls <= 0:
                return error(request_id, -32001, "Read budget exhausted")
            self.calls -= 1
            name = params.get("name")
            if not isinstance(name, str) or name not in DESCRIPTIONS or params.get("arguments", {}) != {}:
                return error(request_id, -32602, "Unknown read-only tool or arguments")
            value = self.evidence.get(name)
            if isinstance(value, str):
                value = value[:200]
            result = {"content": [{"type": "text", "text": json.dumps({"source": "synthetic lab", "value": value})}]}
        else:
            return error(request_id, -32601, "Method not found")
        return {"jsonrpc": "2.0", "id": request_id, "result": result}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--scenario", choices=SCENARIOS, default="normal")
    parser.add_argument("--triage", action="store_true")
    args = parser.parse_args()
    evidence = SCENARIOS[args.scenario]
    if args.triage:
        print(json.dumps(triage(evidence)))
        return
    server = Server(evidence)
    while line := sys.stdin.buffer.readline(MAX_LINE + 1):
        if len(line) > MAX_LINE:
            return
        try:
            reply = server.dispatch(json.loads(line))
        except (ValueError, RecursionError):
            reply = error(None, -32700, "Parse error")
        if reply is not None:
            print(json.dumps(reply), flush=True)

if __name__ == "__main__":
    main()
