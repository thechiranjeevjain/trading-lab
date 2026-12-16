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
    static ExecutorService start(int capacity) { throw new UnsupportedOperationException("Day 13"); }
    static <T> Future<T> accept(Engine engine, LongFunction<T> fn) { throw new UnsupportedOperationException("Day 13"); }
}
