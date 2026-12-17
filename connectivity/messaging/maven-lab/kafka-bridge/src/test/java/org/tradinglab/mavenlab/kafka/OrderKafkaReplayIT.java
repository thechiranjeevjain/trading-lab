package org.tradinglab.mavenlab.kafka;

import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.mavenlab.core.Order;
import org.tradinglab.mavenlab.core.OrderAccepted;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "orderKafkaBroker", matches = "127\\.0\\.0\\.1:[0-9]+")
@Timeout(90)
class OrderKafkaReplayIT {
    private final String broker = System.getProperty("orderKafkaBroker");

    @Test
    void replaysTheDay24WireEventAfterTheConsumerDies(@TempDir Path directory) throws Exception {
        String topic = createTopic();
        var event = new OrderAccepted(new Order("day41-7", 5));
        try (var producer = new KafkaProducer<>(OrderKafkaBridge.producerConfig(broker),
                new StringSerializer(), new StringSerializer())) {
            for (int offset = 0; offset < 2; offset++) {
                assertEquals(offset, producer.send(new ProducerRecord<>(topic, event.order().id(), event.encode()))
                        .get(12, TimeUnit.SECONDS).offset());
            }
        }
        verifyReplay(topic, directory);
    }

    @Test
    @EnabledIfSystemProperty(named = "orderKafkaDay41", matches = "true")
    void replaysACommittedDay41FillThroughTheDay24Consumer(@TempDir Path directory) throws Exception {
        String topic = createTopic();
        Path exchange = Files.createDirectory(directory.resolve("exchange"));
        var command = new DurableOrderFlow.Command(7, 110_010, 5);
        try (var flow = DurableOrderFlow.open(exchange)) {
            var receipt = flow.submit(command).get(5, TimeUnit.SECONDS);
            assertEquals(new DurableOrderFlow.Receipt(1, 7, 110_004, 5), receipt);
            assertEquals(receipt, flow.submit(command).get(5, TimeUnit.SECONDS));
            var balances = flow.balances().get(5, TimeUnit.SECONDS);
            assertEquals(1, balances.fills());
            assertEquals(1_449_980, balances.buyerCash());
        }
        Path wal = exchange.resolve(DurableOrderFlow.JOURNAL);
        byte[] original = Files.readAllBytes(wal);
        for (int offset = 0; offset < 2; offset++) {
            var published = run(directory.resolve("publisher-" + offset + ".log"), 0,
                    "publish", broker, topic, exchange.toString(), "day41");
            assertTrue(published.contains("PUBLISHED id=day41-7 seq=1 offset=" + offset), published);
        }
        assertArrayEquals(original, Files.readAllBytes(wal));
        verifyReplay(topic, directory);
    }

    @Test
    @EnabledIfSystemProperty(named = "orderKafkaEtcd", matches = "true")
    void replaysEtcdAfterPrimaryDeathIntoOneDay24Effect(@TempDir Path directory) throws Exception {
        String endpoint = System.getProperty("day41Etcd", "http://127.0.0.1:2379");
        String namespace = "day41-" + UUID.randomUUID();
        String topic = createTopic();
        String order = "ORDER 7 110010 5";
        String receipt = "RECEIPT 1 7 110004 5";
        String state = "STATE 1 1 1449980 5 550020 15";
        String eventId = "day41-etcd-7";

        try (var primary = Gateway.start(directory.resolve("primary.log"), endpoint, namespace, "primary", true)) {
            long oldEpoch = primary.epoch();
            try (var standby = Gateway.start(directory.resolve("standby.log"), endpoint, namespace, "standby", false);
                 var buyer = primary.connect()) {
                assertEquals("STANDBY " + oldEpoch, standby.awaitLine("STANDBY "));
                Gateway.send(buyer, order);
                assertEquals("COMMITTED " + receipt, primary.awaitLine("COMMITTED "));
                primary.kill();
                try {
                    assertEquals(-1, buyer.getInputStream().read(), "primary acknowledged before it died");
                } catch (SocketException reset) {
                    // A killed peer can reset the socket instead of sending EOF.
                }

                long newEpoch = standby.epoch();
                assertTrue(newEpoch > oldEpoch, "standby must win a new epoch");
                assertEquals(state, standby.request("STATE"));
                System.out.printf("ETCD_KAFKA_TAKEOVER %d -> %d %s%n", oldEpoch, newEpoch, state);

                Path inbox = Files.createDirectory(directory.resolve("etcd-inbox"));
                Path effects = inbox.resolve("applied-orders.log");
                publishEtcd(directory, topic, endpoint, namespace, 0);
                var first = run(directory.resolve("first-consume.log"), 0,
                        "consume", broker, topic, inbox.toString(), "normal");
                assertEquals(1, first.lines().filter(line -> line.startsWith("CONSUME id=")).count(), first);
                assertTrue(first.contains("CONSUME id=" + eventId + " units=5 pid="), first);
                assertTrue(first.contains("REPLAY nextOffset=1 duplicates=0 effects=1 units=5"), first);
                byte[] saved = Files.readAllBytes(effects);
                assertEquals("ORDER_ACCEPTED/1 " + eventId + " 5\n", Files.readString(effects));
                System.out.print(first);

                String retried = standby.request(order);
                assertEquals(receipt, retried);
                System.out.println("CLIENT_RETRY " + retried);
                publishEtcd(directory, topic, endpoint, namespace, 1);
                var replay = run(directory.resolve("etcd-replay.log"), 0,
                        "consume", broker, topic, inbox.toString(), "normal");
                assertTrue(replay.contains("REPLAY nextOffset=2 duplicates=2 effects=1 units=5"), replay);
                assertFalse(replay.contains("CONSUME id="), replay);
                assertArrayEquals(saved, Files.readAllBytes(effects));
                assertEquals(state, standby.request("STATE"));
                System.out.print(replay);
            }
        }
    }

    private void publishEtcd(Path directory, String topic, String endpoint, String namespace, int offset)
            throws Exception {
        Path log = directory.resolve("etcd-publisher-" + offset + ".log");
        var args = List.of("-cp", System.getProperty("bridgeJar"), "org.tradinglab.mavenlab.kafka.EtcdOrderPublisher",
                broker, topic, endpoint, namespace, "day41-etcd");
        String output = awaitExit(start(log, args), log, 0);
        var published = output.lines().filter(line -> line.startsWith("PUBLISHED ")).toList();
        assertEquals(List.of("PUBLISHED id=day41-etcd-7 seq=1 offset=" + offset), published, output);
        System.out.println(published.getFirst());
    }

    private String createTopic() throws Exception {
        String topic = "tradinglab-orders-" + UUID.randomUUID();
        try (var admin = Admin.create(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, broker,
                AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 5_000,
                AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, 8_000))) {
            admin.createTopics(List.of(new NewTopic(topic, 1, (short) 1))).all()
                    .get(10, TimeUnit.SECONDS);
        }
        return topic;
    }

    private void verifyReplay(String topic, Path directory) throws Exception {
        Path inbox = Files.createDirectory(directory.resolve("inbox"));
        run(directory.resolve("crash.log"), 23, "consume", broker, topic, inbox.toString(), "crash-after-save");
        Path effects = inbox.resolve("applied-orders.log");
        byte[] saved = Files.readAllBytes(effects);
        assertEquals("ORDER_ACCEPTED/1 day41-7 5\n", Files.readString(effects));
        var replay = run(directory.resolve("replay.log"), 0, "consume", broker, topic, inbox.toString(), "normal");
        assertTrue(replay.contains("REPLAY nextOffset=2 duplicates=2 effects=1 units=5"), replay);
        assertFalse(replay.contains("CONSUME id="), replay);
        assertArrayEquals(saved, Files.readAllBytes(effects));

        Path clean = Files.createDirectory(directory.resolve("clean-inbox"));
        var rebuilt = run(directory.resolve("rebuilt.log"), 0, "consume", broker, topic, clean.toString(), "normal");
        assertEquals(1, rebuilt.lines().filter(line -> line.startsWith("CONSUME id=day41-7 units=5 pid=")).count());
        assertTrue(rebuilt.contains("REPLAY nextOffset=2 duplicates=1 effects=1 units=5"), rebuilt);
        assertArrayEquals(saved, Files.readAllBytes(clean.resolve("applied-orders.log")));
        System.out.print(replay);
        System.out.print(rebuilt);
    }

    private static String run(Path log, int expectedExit, String... arguments) throws Exception {
        var args = new ArrayList<>(List.of("-jar", System.getProperty("bridgeJar")));
        args.addAll(List.of(arguments));
        return awaitExit(start(log, args), log, expectedExit);
    }

    private static Process start(Path log, List<String> args) throws IOException {
        var java = Path.of(System.getProperty("java.home"), "bin", "java");
        var command = new ArrayList<>(List.of(java.toString(), "-Dorg.slf4j.simpleLogger.defaultLogLevel=warn"));
        command.addAll(args);
        return new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
    }

    private static String awaitExit(Process process, Path log, int expectedExit) throws Exception {
        try {
            assertTrue(process.waitFor(25, TimeUnit.SECONDS), "Kafka bridge subprocess timed out");
            String output = Files.readString(log);
            assertEquals(expectedExit, process.exitValue(), output);
            return output;
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
                assertTrue(process.waitFor(5, TimeUnit.SECONDS), "Kafka bridge subprocess did not stop");
            }
        }
    }

    private record Gateway(Process process, Path output) implements AutoCloseable {
        static Gateway start(Path log, String endpoint, String namespace, String node, boolean hold) throws IOException {
            var args = new ArrayList<>(List.of("-cp", System.getProperty("bridgeJar"),
                    "org.tradinglab.connectivity.FencedOrderGateway", endpoint, namespace, node));
            if (hold) args.add("--hold-after-commit");
            return new Gateway(OrderKafkaReplayIT.start(log, args), log);
        }

        long epoch() throws Exception {
            var fields = awaitLine("PRIMARY ").split(" ");
            awaitLine("READY ");
            return Long.parseLong(fields[1]);
        }

        Socket connect() throws Exception {
            int port = Integer.parseInt(awaitLine("READY ").substring("READY ".length()));
            var socket = new Socket("127.0.0.1", port);
            socket.setSoTimeout(8_000);
            return socket;
        }

        static void send(Socket socket, String request) throws IOException {
            socket.getOutputStream().write((request + "\n").getBytes(StandardCharsets.US_ASCII));
        }

        String request(String request) throws Exception {
            try (var socket = connect()) {
                send(socket, request);
                var reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
                return reader.readLine();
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
            } while (System.nanoTime() - started < TimeUnit.SECONDS.toNanos(20));
            throw new AssertionError("Gateway did not report " + prefix + " in " + Files.readString(output));
        }

        void kill() throws InterruptedException {
            process.destroyForcibly();
            assertTrue(process.waitFor(5, TimeUnit.SECONDS), "gateway subprocess did not stop");
        }

        @Override
        public void close() throws InterruptedException {
            if (process.isAlive()) kill();
        }
    }
}
