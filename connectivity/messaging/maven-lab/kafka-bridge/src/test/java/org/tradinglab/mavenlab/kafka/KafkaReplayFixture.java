package org.tradinglab.mavenlab.kafka;

import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class KafkaReplayFixture {
    private KafkaReplayFixture() {}

    static void publishEtcd(String broker, Path directory, String topic, String endpoint, String namespace, int offset)
            throws Exception {
        Path log = directory.resolve("etcd-publisher-" + offset + ".log");
        var args = List.of("-cp", System.getProperty("bridgeJar"), "org.tradinglab.mavenlab.kafka.EtcdOrderPublisher",
                broker, topic, endpoint, namespace, "day41-etcd");
        String output = awaitExit(start(log, args), log, 0);
        var published = output.lines().filter(line -> line.startsWith("PUBLISHED ")).toList();
        assertEquals(List.of("PUBLISHED id=day41-etcd-7 seq=1 offset=" + offset), published, output);
        System.out.println(published.getFirst());
    }

    static String createTopic(String broker) throws Exception {
        String topic = "tradinglab-orders-" + UUID.randomUUID();
        try (var admin = Admin.create(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, broker,
                AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 5_000,
                AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, 8_000))) {
            admin.createTopics(List.of(new NewTopic(topic, 1, (short) 1))).all()
                    .get(10, TimeUnit.SECONDS);
        }
        return topic;
    }

    static String run(Path log, int expectedExit, String... arguments) throws Exception {
        var args = new ArrayList<>(List.of("-jar", System.getProperty("bridgeJar")));
        args.addAll(List.of(arguments));
        return awaitExit(start(log, args), log, expectedExit);
    }

    static Process start(Path log, List<String> args) throws IOException {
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

    static String awaitLine(Process process, Path output, String prefix) throws Exception {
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

    static void kill(Process process) throws InterruptedException {
        process.destroyForcibly();
        assertTrue(process.waitFor(5, TimeUnit.SECONDS), "gateway subprocess did not stop");
    }

}
