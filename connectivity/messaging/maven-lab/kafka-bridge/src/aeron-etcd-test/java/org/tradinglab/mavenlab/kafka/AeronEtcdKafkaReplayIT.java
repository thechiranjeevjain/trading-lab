package org.tradinglab.mavenlab.kafka;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.driver.ThreadingMode;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.options.GetOption;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.tradinglab.connectivity.AeronOffer;
import org.tradinglab.connectivity.FencedAeronOrderGateway;
import org.tradinglab.exchange.DurableOrderFlow.Balances;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;
import org.tradinglab.exchange.EtcdOrderJournal;

import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.mavenlab.kafka.KafkaReplayFixture.createTopic;
import static org.tradinglab.mavenlab.kafka.KafkaReplayFixture.publishEtcd;
import static org.tradinglab.mavenlab.kafka.KafkaReplayFixture.run;

@EnabledIfSystemProperty(named = "orderKafkaBroker", matches = "127\\.0\\.0\\.1:[0-9]+")
@EnabledIfSystemProperty(named = "orderKafkaAeronEtcd", matches = "true")
@Timeout(120)
class AeronEtcdKafkaReplayIT {
    private static final String CHANNEL = "aeron:ipc?term-length=64k";
    private static final String RECEIPT = "RECEIPT 1 7 110004 5";
    private static final Balances EMPTY = new Balances(0, 0, 2_000_000, 0, 0, 20);
    private static final Balances SETTLED = new Balances(1, 1, 1_449_980, 5, 550_020, 15);
    private static final String EVENT = "day41-etcd-7";
    private static final Duration WAIT = Duration.ofSeconds(8);
    private final String broker = System.getProperty("orderKafkaBroker");

    @Test
    void replaysAnItchGapThenRecoversOneFillAndOneEffectAfterPrimaryDeath(@TempDir Path directory)
            throws Exception {
        String endpoint = System.getProperty("day41Etcd", "http://127.0.0.1:2379");
        String namespace = "day41-aeron-" + UUID.randomUUID();
        String topic = createTopic(broker);
        Path inbox = Files.createDirectory(directory.resolve("inbox"));
        Path effects = inbox.resolve("applied-orders.log");
        byte[] enter = order(7, 5);
        var driverContext = new MediaDriver.Context().aeronDirectoryName(directory.resolve("driver").toString())
                .threadingMode(ThreadingMode.SHARED).dirDeleteOnShutdown(true);

        try (var driver = MediaDriver.launch(driverContext);
                var aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var journal = Client.builder().endpoints(EtcdOrderJournal.endpoint(endpoint)).build();
                var primary = Gateway.launch(directory.resolve("primary.log"), endpoint, namespace,
                        "primary", driver.aeronDirectoryName(), 71, 72, true);
                var primaryLink = Link.connect(aeron, 71, 72, 100)) {
            long oldEpoch = primary.epoch();
            assertEquals("AERON_STATE " + EMPTY, primary.awaitLine("AERON_STATE "));
            try (var standby = Gateway.launch(directory.resolve("standby.log"), endpoint, namespace,
                    "standby", driver.aeronDirectoryName(), 73, 74, false)) {
                assertEquals("STANDBY " + oldEpoch, standby.awaitLine("STANDBY "));

                assertEquals("APPLIED", primaryLink.exchange('F', add(1, 10, 100)));
                assertEquals("GAP", primaryLink.exchange('F', execute(3, 10, 30)));
                assertEquals("BOOK_UNAVAILABLE", primaryLink.exchange('O', enter));
                assertTrue(frames(journal, namespace).isEmpty());
                assertEquals("APPLIED", primaryLink.exchange('F', add(2, 20, 200)));
                assertEquals("BOOK_UNAVAILABLE", primaryLink.exchange('O', enter));
                assertEquals("APPLIED", primaryLink.exchange('F', execute(3, 10, 30)));
                assertEquals("DUPLICATE", primaryLink.exchange('F', execute(3, 10, 30)));
                System.out.println("AERON_ITCH_RECOVERED gap=2 replay=2,3 duplicate=3 recordsBeforeEnter=0");

                long missingReply = primaryLink.send('O', enter);
                assertEquals("AERON_RECEIPT " + RECEIPT + " " + SETTLED, primary.awaitLine("AERON_RECEIPT "));
                assertTrue(primary.process().isAlive());
                primaryLink.expectNoReply(missingReply);
                var committed = frames(journal, namespace);
                assertEquals(1, committed.size());
                assertEquals(List.of(new Receipt(1, 7, 110_004, 5)),
                        EtcdOrderJournal.committedReceipts(journal, namespace));
                primary.kill();
                primaryLink.expectNoReply(missingReply);
                System.out.println("AERON_PRIMARY_KILLED afterCommit=true replyPublished=false");

                long newEpoch = standby.epoch();
                assertTrue(newEpoch > oldEpoch);
                assertEquals("AERON_STATE " + SETTLED, standby.awaitLine("AERON_STATE "));
                System.out.printf("AERON_ETCD_TAKEOVER %d -> %d %s%n", oldEpoch, newEpoch, SETTLED);

                publishEtcd(broker, directory, topic, endpoint, namespace, 0);
                String first = run(directory.resolve("first-consume.log"), 0,
                        "consume", broker, topic, inbox.toString(), "normal");
                assertEquals(1, first.lines().filter(line -> line.startsWith("CONSUME id=" + EVENT + " units=5")).count(), first);
                assertTrue(first.contains("REPLAY nextOffset=1 duplicates=0 effects=1 units=5"), first);
                assertEquals("ORDER_ACCEPTED/1 " + EVENT + " 5\n", Files.readString(effects));
                byte[] applied = Files.readAllBytes(effects);
                System.out.print(first);

                try (var standbyLink = Link.connect(aeron, 73, 74, 200)) {
                    assertEquals("APPLIED", standbyLink.exchange('F', add(1, 10, 100)));
                    assertEquals("GAP", standbyLink.exchange('F', execute(3, 10, 30)));
                    assertEquals(RECEIPT, standbyLink.exchange('O', enter));
                    assertEquals("AERON_RECEIPT " + RECEIPT + " " + SETTLED, standby.awaitLine("AERON_RECEIPT "));
                    assertEquals("REJECT command ID conflict", standbyLink.exchange('O', order(7, 6)));
                    assertEquals("BOOK_UNAVAILABLE", standbyLink.exchange('O', order(8, 1)));
                    assertEquals(committed, frames(journal, namespace));
                }
                System.out.println("AERON_OUCH_RETRY " + RECEIPT + " journalUnchanged=true");

                publishEtcd(broker, directory, topic, endpoint, namespace, 1);
                String replay = run(directory.resolve("replay.log"), 0,
                        "consume", broker, topic, inbox.toString(), "normal");
                assertTrue(replay.contains("REPLAY nextOffset=2 duplicates=2 effects=1 units=5"), replay);
                assertFalse(replay.contains("CONSUME id="), replay);
                assertArrayEquals(applied, Files.readAllBytes(effects));
                assertEquals(committed, frames(journal, namespace));
                System.out.print(replay);
            }
        }
    }

    private record Frame(ByteSequence key, long revision, ByteSequence payload) {}

    private static List<Frame> frames(Client client, String namespace) throws Exception {
        var prefix = ByteSequence.from("/" + namespace + "/orders/", StandardCharsets.UTF_8);
        var result = client.getKVClient().get(prefix, GetOption.builder().isPrefix(true).build())
                .get(5, TimeUnit.SECONDS);
        return result.getKvs().stream().map(entry ->
                new Frame(entry.getKey(), entry.getModRevision(), entry.getValue())).toList();
    }

    private record Gateway(Process process, Path log) implements AutoCloseable {
        static Gateway launch(Path log, String endpoint, String namespace, String node, String driver,
                              int requests, int replies, boolean hold) throws Exception {
            var args = new java.util.ArrayList<>(List.of("--add-opens", "java.base/jdk.internal.misc=ALL-UNNAMED",
                    "-cp", System.getProperty("bridgeJar"), FencedAeronOrderGateway.class.getName(),
                    endpoint, namespace, node, driver, Integer.toString(requests), Integer.toString(replies)));
            if (hold) args.add("--hold-after-commit");
            return new Gateway(KafkaReplayFixture.start(log, args), log);
        }

        long epoch() throws Exception {
            return Long.parseLong(awaitLine("AERON_READY ").substring("AERON_READY ".length()));
        }

        String awaitLine(String prefix) throws Exception {
            return KafkaReplayFixture.awaitLine(process, log, prefix);
        }

        void kill() throws InterruptedException {
            KafkaReplayFixture.kill(process);
        }

        @Override public void close() throws InterruptedException {
            if (process.isAlive()) kill();
        }
    }

    private static final class Link implements AutoCloseable {
        private final Publication requests;
        private final Subscription replies;
        private long correlation;

        private Link(Publication requests, Subscription replies, long correlation) {
            this.requests = requests;
            this.replies = replies;
            this.correlation = correlation;
        }

        static Link connect(Aeron aeron, int requestStream, int replyStream, long start) {
            Publication requests = aeron.addPublication(CHANNEL, requestStream);
            try {
                return new Link(requests, aeron.addSubscription(CHANNEL, replyStream), start);
            } catch (RuntimeException failure) {
                requests.close();
                throw failure;
            }
        }

        long send(char type, byte[] bytes) throws Exception {
            await(() -> requests.isConnected() && replies.isConnected(), "Aeron link");
            long id = ++correlation;
            var payload = new UnsafeBuffer(ByteBuffer.allocate(9 + bytes.length)
                    .put((byte) type).putLong(id).put(bytes).array());
            long result = AeronOffer.send(() -> requests.offer(payload, 0, payload.capacity()),
                    AeronEtcdKafkaReplayIT::pause, 2_000);
            assertTrue(result > 0, "Aeron request must be enqueued");
            return id;
        }

        String exchange(char type, byte[] payload) throws Exception {
            long id = send(type, payload);
            var result = new AtomicReference<String>();
            await(() -> {
                result.set(poll(id));
                return result.get() != null;
            }, "reply correlation " + id);
            return result.get();
        }

        void expectNoReply(long id) {
            assertNull(poll(id), "primary replied to the held OUCH request");
        }

        private String poll(long id) {
            var match = new AtomicReference<String>();
            replies.poll((buffer, offset, length, header) -> {
                long replyId = buffer.getLong(offset, ByteOrder.BIG_ENDIAN);
                if (replyId >= id) {
                    assertEquals(id, replyId);
                    match.set(buffer.getStringWithoutLengthAscii(offset + Long.BYTES, length - Long.BYTES));
                }
            }, 16);
            return match.get();
        }

        @Override public void close() {
            try (requests; replies) {
                // The client connections outlive the local gateway candidates.
            }
        }
    }

    private static byte[] order(int reference, int quantity) {
        return ByteBuffer.allocate(47).put((byte) 'O').putInt(reference).put((byte) 'B').putInt(quantity)
                .put("LAB     ".getBytes(StandardCharsets.US_ASCII)).putLong(110_010)
                .put("0YPNN".getBytes(StandardCharsets.US_ASCII))
                .put("LABORDER      ".getBytes(StandardCharsets.US_ASCII)).putShort((short) 0).array();
    }

    private static byte[] add(long sequence, long reference, int shares) {
        return ByteBuffer.allocate(8 + 36).putLong(sequence).put(8, (byte) 'A').putShort(9, (short) 7)
                .putLong(19, reference).put(27, (byte) 'B').putInt(28, shares).putInt(40, 500).array();
    }

    private static byte[] execute(long sequence, long reference, int shares) {
        return ByteBuffer.allocate(8 + 31).putLong(sequence).put(8, (byte) 'E').putShort(9, (short) 7)
                .putLong(19, reference).putInt(27, shares).array();
    }

    private static void await(BooleanSupplier condition, String label) {
        long deadline = System.nanoTime() + WAIT.toNanos();
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() - deadline >= 0) fail("Timed out waiting for " + label);
            pause();
        }
    }

    private static void pause() {
        LockSupport.parkNanos(200_000);
    }
}
