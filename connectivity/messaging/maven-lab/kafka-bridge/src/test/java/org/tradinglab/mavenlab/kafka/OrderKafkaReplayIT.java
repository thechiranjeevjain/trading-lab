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
        var java = Path.of(System.getProperty("java.home"), "bin", "java");
        var command = new ArrayList<>(List.of(java.toString(), "-jar", System.getProperty("bridgeJar")));
        command.addAll(List.of(arguments));
        var process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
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
}
