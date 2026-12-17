package org.tradinglab.exchange;

import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.KeyValue;
import io.etcd.jetcd.options.GetOption;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.tradinglab.connectivity.FencedOrderGateway;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(65)
class Day41FailoverExerciseTest {
    private static final String ORDER = "ORDER 7 110010 5";
    private static final String RECEIPT = "RECEIPT 1 7 110004 5";
    private static final String ONE_FILL = "STATE 1 1 1449980 5 550020 15";
    private static final GetOption RECORDS = GetOption.builder().isPrefix(true)
            .withSortField(GetOption.SortTarget.KEY).withSortOrder(GetOption.SortOrder.ASCEND).build();

    private final URI endpoint = EtcdOrderJournal.endpoint(
            System.getProperty("day41Etcd", "http://127.0.0.1:2379"));
    private final String namespace = "day41-" + UUID.randomUUID();

    @Test void competingClaimsCannotReplaceTheCurrentEpoch() throws Exception {
        try (var client = Client.builder().endpoints(endpoint).build()) {
            var leases = client.getLeaseClient();
            var kv = client.getKVClient();
            long secondLease = leases.grant(15).get(5, TimeUnit.SECONDS).getID();
            var key = leaderKey();
            var first = ByteSequence.from("first", StandardCharsets.UTF_8);
            var second = ByteSequence.from("second", StandardCharsets.UTF_8);
            try {
                long firstLease = leases.grant(15).get(5, TimeUnit.SECONDS).getID();
                long firstEpoch;
                try {
                    firstEpoch = EtcdOrderJournal.tryElect(kv, key, first, firstLease);
                    assertTrue(firstEpoch > 0);
                    assertEquals(0, EtcdOrderJournal.tryElect(kv, key, second, secondLease));
                    var leader = kv.get(key).get(5, TimeUnit.SECONDS).getKvs().getFirst();
                    assertEquals(first, leader.getValue());
                    assertEquals(firstEpoch, leader.getCreateRevision());
                    assertEquals(firstLease, leader.getLease());
                } finally {
                    leases.revoke(firstLease).get(5, TimeUnit.SECONDS);
                }
                long nextEpoch = EtcdOrderJournal.tryElect(kv, key, second, secondLease);
                assertTrue(nextEpoch > firstEpoch);
            } finally {
                leases.revoke(secondLease).get(5, TimeUnit.SECONDS);
            }
        }
    }

    @Test void killedPrimaryLosesItsLeaseAndStandbyReplaysExactlyOneFill(@TempDir Path dir) throws Exception {
        try (var client = Client.builder().endpoints(endpoint).build();
             var primary = start(dir, "primary", true)) {
            var firstTerm = primary.term();
            try (var standby = start(dir, "standby", false); var buyer = primary.connect()) {
                assertEquals("STANDBY " + firstTerm.epoch(), standby.awaitLine("STANDBY "));
                assertFalse(Files.readString(standby.output()).contains("READY "));
                send(buyer, ORDER);
                assertEquals("COMMITTED " + RECEIPT, primary.awaitLine("COMMITTED "));
                var committed = records(client);
                assertEquals(1, committed.size());
                assertEquals(0, committed.getFirst().getLease(), "the order must outlive the primary's lease");

                // The gateway is blocked before ack for longer than the initial five-second lease.
                TimeUnit.SECONDS.sleep(6);
                var leader = client.getKVClient().get(leaderKey()).get(5, TimeUnit.SECONDS).getKvs().getFirst();
                assertEquals(firstTerm.epoch(), leader.getCreateRevision(), "keepalive must survive a blocked gateway");
                assertFalse(Files.readString(standby.output()).contains("READY "));

                primary.kill();
                try {
                    assertEquals(-1, buyer.getInputStream().read(), "primary acknowledged before it died");
                } catch (SocketException reset) {
                    // Process termination can reset the connection instead of sending EOF.
                }
                assertTrue(standby.term().epoch() > firstTerm.epoch());
                assertEquals(ONE_FILL, standby.request("STATE"));
                assertEquals(RECEIPT, standby.request(ORDER));
                assertEquals("REJECT command ID conflict", standby.request("ORDER 7 110010 6"));
                assertEquals(ONE_FILL, standby.request("STATE"));
                assertSameJournal(committed, records(client));
                System.out.println("TAKEOVER " + firstTerm.epoch() + " -> " + standby.term().epoch()
                        + " " + RECEIPT + " " + ONE_FILL);
            }
        }
    }

    @Test void formerPrimaryCannotWriteAnUnusedSequenceAfterRevocation(@TempDir Path dir) throws Exception {
        try (var client = Client.builder().endpoints(endpoint).build();
             var old = start(dir, "worker", false)) {
            var oldTerm = old.term();
            assertEquals(RECEIPT, old.request(ORDER));
            var committed = records(client);
            // Reuse the worker name to prove that identity is insufficient without a new epoch.
            var replacementLogs = Files.createDirectory(dir.resolve("replacement"));
            try (var next = start(replacementLogs, "worker", false)) {
                assertEquals("STANDBY " + oldTerm.epoch(), next.awaitLine("STANDBY "));
                client.getLeaseClient().revoke(oldTerm.leaseId()).get(5, TimeUnit.SECONDS);
                var nextTerm = next.term();
                assertTrue(nextTerm.epoch() > oldTerm.epoch());
                assertEquals(ONE_FILL, next.request("STATE"));
                assertTrue(old.process().isAlive(), "the old process must still be able to attempt its write");

                // The replacement has not taken sequence 2. An absence check alone would let the stale write win.
                assertEquals("FENCED", old.request("ORDER 8 110010 1"));
                assertSameJournal(committed, records(client));
                assertEquals(ONE_FILL, next.request("STATE"));
                assertEquals("RECEIPT 2 9 110004 1", next.request("ORDER 9 110010 1"));
                assertEquals("STATE 2 2 1339976 6 660024 14", next.request("STATE"));
                assertEquals(2, records(client).size());
                System.out.println("FENCED epoch=" + oldTerm.epoch() + " active=" + nextTerm.epoch()
                        + " rejectedOrder=8 committedOrder=9 sequence=2");
            }
        }
    }

    private ByteSequence leaderKey() {
        return ByteSequence.from("/" + namespace + "/leader", StandardCharsets.UTF_8);
    }

    private List<KeyValue> records(Client client) throws Exception {
        var prefix = ByteSequence.from("/" + namespace + "/orders/", StandardCharsets.UTF_8);
        return client.getKVClient().get(prefix, RECORDS).get(5, TimeUnit.SECONDS).getKvs();
    }

    private static void assertSameJournal(List<KeyValue> before, List<KeyValue> after) {
        assertEquals(before.size(), after.size());
        for (int index = 0; index < before.size(); index++) {
            assertEquals(before.get(index).getKey(), after.get(index).getKey());
            assertEquals(before.get(index).getModRevision(), after.get(index).getModRevision());
            assertEquals(before.get(index).getValue(), after.get(index).getValue());
        }
    }

    private Node start(Path dir, String name, boolean holdAfterCommit) throws IOException {
        var java = Path.of(System.getProperty("java.home"), "bin", "java");
        var classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        var builder = new ProcessBuilder(java.toString(), "-cp", classpath, FencedOrderGateway.class.getName(),
                endpoint.toString(), namespace, name);
        if (holdAfterCommit) builder.command().add("--hold-after-commit");
        var log = dir.resolve(name + ".log");
        return new Node(builder.redirectErrorStream(true).redirectOutput(log.toFile()).start(), log);
    }

    private static void send(Socket socket, String request) throws IOException {
        socket.getOutputStream().write((request + "\n").getBytes(StandardCharsets.US_ASCII));
    }

    private record Term(long epoch, long leaseId) {}

    private record Node(Process process, Path output) implements AutoCloseable {
        Term term() throws Exception {
            var primary = awaitLine("PRIMARY ").split(" ");
            awaitLine("READY ");
            return new Term(Long.parseLong(primary[1]), Long.parseLong(primary[2]));
        }

        Socket connect() throws Exception {
            int port = Integer.parseInt(awaitLine("READY ").substring("READY ".length()));
            var socket = new Socket("127.0.0.1", port);
            socket.setSoTimeout(8_000);
            return socket;
        }

        String request(String request) throws Exception {
            try (var socket = connect()) {
                send(socket, request);
                return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII))
                        .readLine();
            }
        }

        String awaitLine(String prefix) throws Exception {
            long started = System.nanoTime();
            do {
                for (var line : Files.readAllLines(output)) {
                    if (line.startsWith(prefix)) return line;
                }
                if (!process.isAlive()) break;
                Thread.sleep(25);
            } while (System.nanoTime() - started < TimeUnit.SECONDS.toNanos(18));
            throw new AssertionError("Candidate did not report " + prefix + " in " + Files.readString(output));
        }

        void kill() throws InterruptedException {
            process.destroyForcibly();
            assertTrue(process.waitFor(5, TimeUnit.SECONDS), "gateway process did not stop");
        }

        @Override
        public void close() throws InterruptedException {
            if (process.isAlive()) kill();
        }
    }
}
