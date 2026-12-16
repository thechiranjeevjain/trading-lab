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
        throw new UnsupportedOperationException("Day 15");
    }
}
