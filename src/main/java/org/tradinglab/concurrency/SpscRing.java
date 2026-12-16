package org.tradinglab.concurrency;

import java.util.*;

public final class SpscRing {
    private SpscRing() {}
    public static final class Ring<T> {
        final Object[] slots;
        volatile long written;
        volatile long read;

        public Ring(int capacity) {
            if (capacity <= 0 || Integer.bitCount(capacity) != 1) throw new IllegalArgumentException();
            slots = new Object[capacity];
        }

        public boolean offer(T item) { return put(this,item); }
        public Optional<T> poll() { return get(this); }
    }
    static <T> boolean put(Ring<T> ring, T item) { throw new UnsupportedOperationException("Day 14"); }
    static <T> Optional<T> get(Ring<T> ring) { throw new UnsupportedOperationException("Day 14"); }
}
