package org.tradinglab.connectivity;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

final class AeronVenueFixture {
    static final String CHANNEL = "aeron:ipc?term-length=64k";
    static final int REQUESTS = 51;
    static final int REPLIES = 52;
    private static final Duration WAIT = Duration.ofSeconds(8);

    private AeronVenueFixture() {}

    static MediaDriver launch(Path directory) {
        return MediaDriver.launch(new MediaDriver.Context().aeronDirectoryName(directory.toString())
                .threadingMode(ThreadingMode.SHARED).dirDeleteOnShutdown(true));
    }

    static final class Requests {
        private final Publication output;
        private final Subscription input;
        private long lastCorrelation;

        Requests(Publication output, Subscription input) {
            this.output = output;
            this.input = input;
        }

        long send(AeronVenueFlow flow, char type, byte[] body) throws InterruptedException {
            long correlation = ++lastCorrelation;
            var buffer = new UnsafeBuffer(ByteBuffer.allocate(9 + body.length)
                    .put((byte) type).putLong(correlation).put(body).array());
            long accepted = AeronOffer.send(() -> output.offer(buffer, 0, buffer.capacity()),
                    AeronVenueFixture::pause, 2_000);
            assertTrue(accepted > 0, "Aeron must accept the request fragment");
            await(() -> input.poll(flow, 1) == 1, "venue processing");
            return correlation;
        }

        String exchange(AeronVenueFlow flow, Subscription replyIn, char type, byte[] body) throws InterruptedException {
            long correlation = send(flow, type, body);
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

    static byte[] order(int reference, int quantity, long limitTicks) {
        return ByteBuffer.allocate(47).put((byte) 'O').putInt(reference).put((byte) 'B').putInt(quantity)
                .put("LAB     ".getBytes(StandardCharsets.US_ASCII)).putLong(limitTicks)
                .put("0YPNN".getBytes(StandardCharsets.US_ASCII))
                .put("LABORDER      ".getBytes(StandardCharsets.US_ASCII)).putShort((short) 0).array();
    }

    static byte[] add(long sequence, long reference, int shares) {
        return ByteBuffer.allocate(8 + 36).putLong(sequence).put(8, (byte) 'A').putShort(9, (short) 7)
                .putLong(19, reference).put(27, (byte) 'B').putInt(28, shares).putInt(40, 500).array();
    }

    static byte[] execute(long sequence, long reference, int shares) {
        return ByteBuffer.allocate(8 + 31).putLong(sequence).put(8, (byte) 'E').putShort(9, (short) 7)
                .putLong(19, reference).putInt(27, shares).array();
    }

    static void await(BooleanSupplier condition, String description) {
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
