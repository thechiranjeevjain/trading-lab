"""Synthetic TCP stream and UDP datagram round trips over loopback."""
import argparse
import socket
import time

def run(hold):
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as listener, \
            socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as udp_server:
        listener.bind(("127.0.0.1", 0))
        listener.listen(1)
        listener.settimeout(3)
        udp_server.bind(("127.0.0.1", 0))
        udp_server.settimeout(3)
        print("TCP", listener.getsockname(), "UDP", udp_server.getsockname(), flush=True)
        time.sleep(hold)
        with socket.create_connection(listener.getsockname(), timeout=3) as client:
            client.sendall(b"EUR/")
            client.sendall(b"USD\n")
            client.shutdown(socket.SHUT_WR)
            peer, _ = listener.accept()
            with peer, peer.makefile("rb") as framed:
                peer.settimeout(3)
                assert framed.readline(32) == b"EUR/USD\n"
                assert framed.read(1) == b""
                print("TCP line assembled and EOF observed")
        with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as client:
            client.sendto(b"EUR/USD", udp_server.getsockname())
            result, sender = udp_server.recvfrom(32)
            assert result == b"EUR/USD" and sender[0] == "127.0.0.1"
            print("UDP one datagram observed")

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--hold", default=0, type=int, choices=range(0,11))
    run(parser.parse_args().hold)
