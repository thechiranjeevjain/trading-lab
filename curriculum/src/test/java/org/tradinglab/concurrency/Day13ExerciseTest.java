package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.LongFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.concurrency.SingleWriter.*;

@Timeout(10)
class Day13ExerciseTest {
    @Test void commandsRunOnOneOwnerInAdmissionOrder() throws Exception {
        try (var engine = new Engine(3)) {
            var seen = new ArrayList<String>();
            var first = engine.submit(n -> { seen.add(Thread.currentThread().getName()); return n; });
            var second = engine.submit(n -> { seen.add(Thread.currentThread().getName()); return n; });
            assertEquals(1,first.get(1,TimeUnit.SECONDS));
            assertEquals(2,second.get(1,TimeUnit.SECONDS));
            assertEquals(List.of("matching-writer","matching-writer"),seen);
            engine.close();
            assertTrue(engine.await(1000));
            assertThrows(RejectedExecutionException.class,() -> engine.submit(n -> n));
        }
    }

    @Test void aFullQueueRejectsWithoutConsumingSequence() throws Exception {
        try (var engine = new Engine(1)) {
            var entered = new CountDownLatch(1);
            var release = new CountDownLatch(1);
            var first = engine.submit(n -> {
                entered.countDown();
                try { release.await(); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                return n;
            });
            try {
                assertTrue(entered.await(1,TimeUnit.SECONDS));
                var second = engine.submit(n -> n);
                assertThrows(RejectedExecutionException.class,() -> engine.submit(n -> n));
                release.countDown();
                assertEquals(1,first.get(1,TimeUnit.SECONDS));
                assertEquals(2,second.get(1,TimeUnit.SECONDS));
            } finally {
                release.countDown();
            }
        }
    }
}
