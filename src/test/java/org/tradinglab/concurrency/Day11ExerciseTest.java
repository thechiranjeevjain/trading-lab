package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.concurrency.WorkQueue.*;

@Timeout(10)
class Day11ExerciseTest {
    @Test void closeWakesBlockedProducerAndDrains() throws Exception {
        var queue = new WorkQueue.Queue<Integer>(1);
        queue.put(1);
        try (var workers = Executors.newVirtualThreadPerTaskExecutor()) {
            var started = new CountDownLatch(1);
            var blocked = workers.submit(() -> {
                started.countDown();
                assertThrows(RejectedExecutionException.class,() -> queue.put(2));
            });
            assertTrue(started.await(1,TimeUnit.SECONDS));
            queue.close();
            blocked.get(1,TimeUnit.SECONDS);
            assertEquals(1,queue.take().orElseThrow());
            assertTrue(queue.take().isEmpty());
        }
    }

    @Test void interruptionAndTaskFailureDoNotPoisonThePool() throws Exception {
        var queue = new WorkQueue.Queue<Integer>(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var interrupted = executor.submit(() -> {
                Thread.currentThread().interrupt();
                assertThrows(InterruptedException.class, queue::take);
            });
            interrupted.get(1,TimeUnit.SECONDS);
        }
        try (var pool = new Pool(1,2)) {
            var failure = pool.submit(() -> { throw new IllegalArgumentException(); });
            assertThrows(ExecutionException.class, () -> failure.get(1,TimeUnit.SECONDS));
            pool.submit(() -> {}).get(1,TimeUnit.SECONDS);
            pool.close();
            assertTrue(pool.await(1000));
            assertThrows(RejectedExecutionException.class,() -> pool.submit(() -> {}));
        }
    }
}
