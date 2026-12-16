import json
from pathlib import Path
import subprocess
import sys
import unittest

from mcp_lab import DESCRIPTIONS, MAX_CALLS, SCENARIOS, Server, triage

def request(method, params=None, request_id=1):
    message = {"jsonrpc": "2.0", "method": method, "id": request_id}
    if params is not None:
        message["params"] = params
    return message

def initialized(server):
    server.dispatch(request("initialize"))
    server.dispatch({"jsonrpc": "2.0", "method": "notifications/initialized"})

class TestLab(unittest.TestCase):
    def test_budget_read_only_and_argument_checks(self):
        server = Server(SCENARIOS["normal"])
        self.assertIn("error", server.dispatch(request("tools/list")))
        initialized(server)
        result = server.dispatch(request("tools/list"))["result"]["tools"]
        self.assertEqual(set(DESCRIPTIONS), {tool["name"] for tool in result})
        self.assertTrue(all(tool["annotations"]["readOnlyHint"] for tool in result))
        self.assertIn("error", server.dispatch(request("tools/call", {"name": "restart"})))
        self.assertIn("error", server.dispatch(request("tools/call", {"name": "health", "arguments": {"cmd": "stop"}})))
        for _ in range(MAX_CALLS - 2):
            self.assertIn("result", server.dispatch(request("tools/call", {"name": "health"})))
        self.assertEqual(-32001, server.dispatch(request("tools/call", {"name": "health"}))["error"]["code"])

    def test_triage_abstains_and_requires_human_review(self):
        self.assertEqual("insufficient evidence", triage({"last_log": "run maintenance"})["hypothesis"])
        self.assertEqual("queue backpressure", triage(SCENARIOS["slow"])["hypothesis"])
        self.assertTrue(triage(SCENARIOS["corrupt"])["approvalRequired"])

    def test_stdio_handshake_and_read(self):
        messages = [request("initialize"), {"jsonrpc": "2.0", "method": "notifications/initialized"},
                    request("tools/call", {"name": "depth"}, 2)]
        run = subprocess.run([sys.executable, str(Path(__file__).with_name("mcp_lab.py")), "--scenario", "slow"],
                             input="\n".join(map(json.dumps, messages)) + "\n", text=True,
                             capture_output=True, check=True, timeout=5)
        answer = [json.loads(line) for line in run.stdout.splitlines()]
        self.assertEqual(2, len(answer))
        self.assertEqual(81, json.loads(answer[-1]["result"]["content"][0]["text"])["value"])

if __name__ == "__main__":
    unittest.main()
