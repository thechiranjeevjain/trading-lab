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
    static <T> boolean put(Ring<T> ring, T item) {
        Objects.requireNonNull(item);
        long cursor = ring.written;
        if (cursor - ring.read == ring.slots.length) return false;
        ring.slots[(int) cursor & (ring.slots.length - 1)] = item;
        ring.written = cursor + 1;
        return true;
    }

    @SuppressWarnings("unchecked")
    static <T> Optional<T> get(Ring<T> ring) {
        long cursor = ring.read;
        if (cursor == ring.written) return Optional.empty();
        int index = (int) cursor & (ring.slots.length - 1);
        T item = (T) ring.slots[index];
        ring.slots[index] = null;
        ring.read = cursor + 1;
        return Optional.of(item);
    }
}
