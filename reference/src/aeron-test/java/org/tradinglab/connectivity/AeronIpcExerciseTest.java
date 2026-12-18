package org.tradinglab.connectivity;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.driver.ThreadingMode;
import io.aeron.logbuffer.FragmentHandler;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;
import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class AeronIpcExerciseTest {
    private static final Duration WAIT = Duration.ofSeconds(8);
    @TempDir Path temp;

    @Test
    void recoversFromRealIpcBackpressureWithoutRepeatingAnAcceptedFragment() throws Exception {
        String channel = "aeron:ipc?term-length=64k";
        int stream = 41;
        var context = new MediaDriver.Context().aeronDirectoryName(temp.resolve("driver").toString())
                .threadingMode(ThreadingMode.SHARED).dirDeleteOnShutdown(true);
        try (var driver = MediaDriver.launch(context);
                var sending = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var receiving = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                Publication publication = sending.addPublication(channel, stream);
                Subscription subscription = receiving.addSubscription(channel, stream)) {
            var payload = new UnsafeBuffer(new byte[1024]);
            // Wait for the image before starting the stalled-subscriber portion.
            long deadline = System.nanoTime() + WAIT.toNanos();
            while (!publication.isConnected() && System.nanoTime() < deadline) {
                pause();
            }
            assertTrue(publication.isConnected(), "IPC publication should connect");

            int next = 0;
            long result = 0;
            for (; next < 1024; next++) {
                payload.putInt(0, next);
                result = AeronOffer.send(() -> publication.offer(payload, 0, payload.capacity()),
                        AeronIpcExerciseTest::pause, 16);
                if (result == Publication.BACK_PRESSURED) {
                    break;
                }
                assertTrue(result > 0, "Unexpected Aeron offer result " + result);
            }
            assertEquals(Publication.BACK_PRESSURED, result, "Subscriber stalled without polling");
            assertTrue(next > 0);
            assertTrue(next < 1024);

            List<Integer> received = new ArrayList<>();
            FragmentHandler append = (buffer, offset, length, header) -> received.add(buffer.getInt(offset));
            long retried = AeronOffer.send(() -> publication.offer(payload, 0, payload.capacity()),
                    () -> {
                        subscription.poll(append, 16);
                        pause();
                    }, 2_000);
            assertTrue(retried > 0, "Retry after the receiver advances the position");
            deadline = System.nanoTime() + WAIT.toNanos();
            while (received.size() <= next && System.nanoTime() < deadline) {
                subscription.poll(append, 16);
                pause();
            }
            subscription.poll(append, 16);
            assertEquals(next + 1, received.size());
            for (int i = 0; i <= next; i++) {
                assertEquals(i, received.get(i));
            }
        }
    }

    @Test
    void boundsRetriesAndStopsAfterTheFirstSuccess() throws Exception {
        var statuses = new long[]{Publication.NOT_CONNECTED, Publication.BACK_PRESSURED, Publication.ADMIN_ACTION, 128, 256};
        var attempts = new AtomicInteger();
        var idles = new AtomicInteger();
        assertEquals(128, AeronOffer.send(() -> statuses[attempts.getAndIncrement()], idles::incrementAndGet, 5));
        assertEquals(4, attempts.get());
        assertEquals(3, idles.get());

        attempts.set(0);
        idles.set(0);
        assertEquals(Publication.BACK_PRESSURED, AeronOffer.send(() -> {
            attempts.incrementAndGet();
            return Publication.BACK_PRESSURED;
        }, idles::incrementAndGet, 3));
        assertEquals(3, attempts.get());
        assertEquals(2, idles.get());
    }

    @Test
    void failsFastOnTerminalResultsAndHonorsInterruptBeforeAnotherOffer() throws Exception {
        for (long terminal : new long[]{Publication.CLOSED, Publication.MAX_POSITION_EXCEEDED}) {
            assertEquals(terminal, AeronOffer.send(() -> terminal, () -> fail("Must not retry"), 5));
        }
        assertThrows(IllegalArgumentException.class, () -> AeronOffer.send(() -> 1, () -> {}, 0));

        var attempts = new AtomicInteger();
        try {
            assertThrows(InterruptedException.class, () -> AeronOffer.send(() -> {
                attempts.incrementAndGet();
                return Publication.BACK_PRESSURED;
            }, Thread.currentThread()::interrupt, 5));
            assertTrue(Thread.currentThread().isInterrupted());
            assertEquals(1, attempts.get());
        } finally {
            Thread.interrupted();
        }
    }

    private static void pause() {
        LockSupport.parkNanos(200_000);
    }
}
