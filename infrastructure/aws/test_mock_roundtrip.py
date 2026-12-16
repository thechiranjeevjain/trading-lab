import hashlib
import unittest
from moto.moto_server.threaded_moto_server import ThreadedMotoServer
from mock_roundtrip import roundtrip

class TestMotoRoundtrip(unittest.TestCase):
    def test_serves_an_s3_roundtrip_only_on_loopback(self):
        server = ThreadedMotoServer(ip_address="127.0.0.1", port=0, verbose=False)
        server.start()
        self.addCleanup(server.stop)
        endpoint, port = server.get_host_and_port()
        self.assertEqual("127.0.0.1", endpoint)
        self.assertEqual(hashlib.sha256(b"EUR/USD,110025,100\n").hexdigest(), roundtrip(port))

    def test_rejects_invalid_or_non_numeric_ports(self):
        for port in (0, "https://example.org", 65536):
            with self.subTest(port=port), self.assertRaises(ValueError):
                roundtrip(port)
