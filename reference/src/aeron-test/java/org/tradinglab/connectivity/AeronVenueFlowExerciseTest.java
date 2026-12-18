package org.tradinglab.connectivity;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.driver.ThreadingMode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AeronVenueFlowExerciseTest {
    private static final String CHANNEL = "aeron:ipc?term-length=64k";
    private static final int REQUESTS = 51;
    private static final int REPLIES = 52;
    private static final Duration WAIT = Duration.ofSeconds(8);
    @TempDir Path temp;

    @Test
    void recoversTheFeedAndRetriesAnOrderWhoseFirstReplyCouldNotBePublished() throws Exception {
        var feed = new ItchRecovery(7);
        var orders = new OuchOrderEntry(1_000);
        var driverContext = new MediaDriver.Context().aeronDirectoryName(temp.resolve("driver").toString())
                .threadingMode(ThreadingMode.SHARED).dirDeleteOnShutdown(true);
        try (var driver = MediaDriver.launch(driverContext);
                var client = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var venue = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var requestOut = client.addPublication(CHANNEL, REQUESTS);
                var requestIn = venue.addSubscription(CHANNEL, REQUESTS);
                var replyOut = venue.addPublication(CHANNEL, REPLIES)) {
            await(requestOut::isConnected, "request connection");
            var transport = new Requests(requestOut, requestIn, new AeronVenueFlow(feed, orders, replyOut));
            byte[] enter = order(7, 4);

            try (var replyIn = client.addSubscription(CHANNEL, REPLIES)) {
                await(replyOut::isConnected, "reply connection");
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(replyIn, 'O', enter));
                assertEquals("APPLIED", transport.exchange(replyIn, 'F', add(1, 10, 100)));
                assertEquals("GAP", transport.exchange(replyIn, 'F', execute(3, 10, 30)));
                assertTrue(feed.isStale());
                assertEquals(1, feed.view().sequence());
                assertEquals(100, feed.view().book().get(10L).remaining());
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(replyIn, 'O', enter));

                assertEquals("APPLIED", transport.exchange(replyIn, 'F', add(2, 20, 200)));
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(replyIn, 'O', enter));
                assertEquals("APPLIED", transport.exchange(replyIn, 'F', execute(3, 10, 30)));
                assertEquals("DUPLICATE", transport.exchange(replyIn, 'F', execute(3, 10, 30)));
                assertEquals(3, feed.view().sequence());
                assertEquals(70, feed.view().book().get(10L).remaining());
                assertFalse(feed.isStale());
                assertEquals(0, orders.openOrders());
                assertEquals(0, orders.reserved());
                assertEquals(0, transport.flow.unpublishedReplies());
            }

            // Let Aeron observe the disconnect. The order can reach the venue, but its reply cannot reach the client.
            await(() -> !replyOut.isConnected(), "reply disconnect");
            transport.send('O', enter);
            assertEquals(400, orders.reserved());
            assertEquals(1, orders.openOrders());
            assertEquals(1, transport.flow.unpublishedReplies());

            try (var replyIn = client.addSubscription(CHANNEL, REPLIES)) {
                await(replyOut::isConnected, "reply reconnect");
                assertEquals("GAP", transport.exchange(replyIn, 'F', execute(5, 10, 1)));
                assertTrue(feed.isStale());

                // The new wire correlation still carries the same OUCH business reference and payload.
                assertEquals("ACCEPTED", transport.exchange(replyIn, 'O', enter));
                assertEquals("CONFLICT", transport.exchange(replyIn, 'O', order(7, 5)));
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(replyIn, 'O', order(8, 1)));
                assertEquals(400, orders.reserved());
                assertEquals(1, orders.openOrders());

                byte[] cancel = ByteBuffer.allocate(9).put((byte) 'X').putInt(7).putInt(0).array();
                assertEquals("CANCELLED", transport.exchange(replyIn, 'O', cancel));
                assertEquals("CANCELLED", transport.exchange(replyIn, 'O', cancel));
                assertEquals(0, orders.openOrders());
                assertEquals(0, orders.reserved());
                assertEquals(1, transport.flow.unpublishedReplies());
                assertEquals(70, feed.view().book().get(10L).remaining());
            }
        }
    }

    private static final class Requests {
        private final Publication output;
        private final Subscription input;
        private final AeronVenueFlow flow;
        private long lastCorrelation;

        private Requests(Publication output, Subscription input, AeronVenueFlow flow) {
            this.output = output;
            this.input = input;
            this.flow = flow;
        }

        private long send(char type, byte[] body) throws InterruptedException {
            long correlation = ++lastCorrelation;
            var buffer = new UnsafeBuffer(ByteBuffer.allocate(9 + body.length)
                    .put((byte) type).putLong(correlation).put(body).array());
            long accepted = AeronOffer.send(() -> output.offer(buffer, 0, buffer.capacity()),
                    AeronVenueFlowExerciseTest::pause, 2_000);
            assertTrue(accepted > 0, "Aeron must accept the request fragment");
            await(() -> input.poll(flow, 1) == 1, "venue processing");
            return correlation;
        }

        private String exchange(Subscription replyIn, char type, byte[] body) throws InterruptedException {
            long correlation = send(type, body);
            List<String> received = new ArrayList<>(1);
            await(() -> {
                replyIn.poll((buffer, offset, length, header) -> {
                    long responseId = buffer.getLong(offset, ByteOrder.BIG_ENDIAN);
                    // After reconnect the subscription may see an earlier reply still in the log.
                    if (responseId >= correlation) {
                        assertEquals(correlation, responseId, "Unexpected future reply");
                        received.add(buffer.getStringWithoutLengthAscii(offset + Long.BYTES, length - Long.BYTES));
                    }
                }, 1);
                return !received.isEmpty();
            }, "reply for request " + correlation);
            return received.getFirst();
        }
    }

    private static byte[] order(int reference, int quantity) {
        return ByteBuffer.allocate(47).put((byte) 'O').putInt(reference).put((byte) 'B').putInt(quantity)
                .put("LAB     ".getBytes(StandardCharsets.US_ASCII)).putLong(100)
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

    private static void await(BooleanSupplier condition, String description) {
        long deadline = System.nanoTime() + WAIT.toNanos();
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() - deadline >= 0) {
                fail("Timed out waiting for " + description);
            }
            pause();
        }
    }

    private static void pause() {
        LockSupport.parkNanos(200_000);
    }
}
