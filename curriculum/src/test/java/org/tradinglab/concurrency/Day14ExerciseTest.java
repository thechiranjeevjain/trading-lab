package org.tradinglab.concurrency;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.concurrency.SpscRing.*;

@Timeout(10)
class Day14ExerciseTest {
    @Test void fullEmptyAndWrapPreserveFifo() {
        var ring = new Ring<Integer>(2);
        assertTrue(ring.poll().isEmpty());
        ring.read = ring.written = Long.MAX_VALUE;
        assertTrue(ring.offer(1));
        assertTrue(ring.offer(2));
        assertFalse(ring.offer(3));
        assertEquals(1,ring.poll().orElseThrow());
        assertTrue(ring.offer(3));
        assertEquals(2,ring.poll().orElseThrow());
        assertEquals(3,ring.poll().orElseThrow());
        assertTrue(ring.poll().isEmpty());
    }

    @Test void transfersAcrossThreads() throws Exception {
        var ring = new Ring<Integer>(16);
        var producer = java.util.concurrent.CompletableFuture.runAsync(() -> {
            for (int i=0;i<5000;i++) {
                long deadline = System.nanoTime() + 2_000_000_000;
                while (!ring.offer(i)) {
                    if (System.nanoTime() > deadline) fail("producer stalled");
                    Thread.onSpinWait();
                }
            }
        });
        for (int i=0;i<5000;i++) {
            long deadline = System.nanoTime() + 2_000_000_000;
            Optional<Integer> value;
            while ((value = ring.poll()).isEmpty()) {
                if (System.nanoTime() > deadline) fail("consumer stalled");
                Thread.onSpinWait();
            }
            assertEquals(i,value.orElseThrow());
        }
        producer.get(2,java.util.concurrent.TimeUnit.SECONDS);
    }
}
