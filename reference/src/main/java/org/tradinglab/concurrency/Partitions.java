package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongFunction;

public final class Partitions {
    private Partitions() {}
    public static final class Router implements AutoCloseable {
        final Map<String,SingleWriter.Engine> engines = new HashMap<>();
        final AtomicLong inFlight = new AtomicLong();
        final long budget;

        public Router(Set<String> symbols,int depth,long budget) {
            if (symbols.isEmpty() || budget <= 0) throw new IllegalArgumentException();
            symbols.forEach(symbol -> engines.put(symbol,new SingleWriter.Engine(depth)));
            this.budget = budget;
        }

        public void close() { engines.values().forEach(SingleWriter.Engine::close); }
    }
    public static <T> Future<T> admit(Router router,String symbol,long units,LongFunction<T> task) {
        var engine = router.engines.get(symbol);
        if (units <= 0 || engine == null || task == null) throw new IllegalArgumentException();
        long previous = router.inFlight.getAndUpdate(used -> units <= router.budget - used ? used + units : used);
        if (units > router.budget - previous) throw new RejectedExecutionException("shared budget");
        // Expose cancellation independently from the engine queue. Even a cancelled task must release admission.
        var result = new CompletableFuture<T>();
        try {
            engine.submit(sequence -> {
                T value;
                try {
                    value = result.isCancelled() ? null : task.apply(sequence);
                } catch (Throwable failed) {
                    router.inFlight.addAndGet(-units);
                    result.completeExceptionally(failed);
                    return null;
                }
                router.inFlight.addAndGet(-units);
                result.complete(value);
                return null;
            });
        } catch (RuntimeException rejected) {
            router.inFlight.addAndGet(-units);
            throw rejected;
        }
        return result;
    }
}
