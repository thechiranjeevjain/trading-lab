package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.concurrency.Partitions.*;

@Timeout(10)
class Day15ExerciseTest {
    @Test void symbolsOwnSequenceAndShareAdmissionBudget() throws Exception {
        try (var router = new Router(Set.of("A","B"),1,3)) {
            var release = new CountDownLatch(1);
            var a = admit(router,"A",2,n -> {
                try { release.await(); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                return n;
            });
            try {
                assertThrows(RejectedExecutionException.class,() -> admit(router,"B",2,n -> n));
                assertEquals(1,admit(router,"B",1,n -> n).get(1,TimeUnit.SECONDS));
            } finally { release.countDown(); }
            assertEquals(1,a.get(1,TimeUnit.SECONDS));
            router.close();
            assertThrows(RejectedExecutionException.class,() -> admit(router,"A",1,n -> n));
            assertEquals(0,router.inFlight.get());
        }
    }
}
