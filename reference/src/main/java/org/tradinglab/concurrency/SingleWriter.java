package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.LongFunction;

public final class SingleWriter {
    private SingleWriter() {}
    public static final class Engine implements AutoCloseable {
        final ExecutorService executor;
        long sequence;

        public Engine(int capacity) { executor = start(capacity); }
        public <T> Future<T> submit(LongFunction<T> task) { return accept(this,task); }
        public void close() { executor.shutdown(); }
        public boolean await(long millis) throws InterruptedException {
            return executor.awaitTermination(millis,TimeUnit.MILLISECONDS);
        }
    }
    static ExecutorService start(int capacity) {
        return new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(capacity),
                Thread.ofPlatform().daemon().name("matching-writer").factory());
    }

    static <T> Future<T> accept(Engine engine, LongFunction<T> fn) {
        Objects.requireNonNull(fn);
        return engine.executor.submit(() -> fn.apply(engine.sequence = Math.incrementExact(engine.sequence)));
    }
}
