package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public final class WorkQueue {
    private WorkQueue() {}
    public static final class Queue<T> {
        final ArrayDeque<T> items = new ArrayDeque<>();
        final ReentrantLock lock = new ReentrantLock();
        final Condition changed = lock.newCondition();
        final int capacity;
        boolean closed;

        public Queue(int capacity) {
            if (capacity <= 0) throw new IllegalArgumentException();
            this.capacity = capacity;
        }

        public void put(T value) throws InterruptedException { enqueue(this,value); }
        public Optional<T> take() throws InterruptedException { return dequeue(this); }
        public void close() { shutdown(this); }
    }

    public static final class Pool implements AutoCloseable {
        final Queue<Runnable> queue;
        final List<Thread> workers = new ArrayList<>();

        public Pool(int size, int capacity) {
            if (size <= 0) throw new IllegalArgumentException();
            queue = new Queue<>(capacity);
            start(this,size);
        }

        public Future<?> submit(Runnable work) throws InterruptedException { return schedule(this,work); }
        public void close() { queue.close(); }
        public boolean await(long millis) throws InterruptedException { return awaitWorkers(this,millis); }
    }
    static <T> void enqueue(Queue<T> q, T item) throws InterruptedException { throw new UnsupportedOperationException("Day 11"); }
    static <T> Optional<T> dequeue(Queue<T> q) throws InterruptedException { throw new UnsupportedOperationException("Day 11"); }
    static <T> void shutdown(Queue<T> q) { throw new UnsupportedOperationException("Day 11"); }
    static void start(Pool pool, int size) { throw new UnsupportedOperationException("Day 11"); }
    static Future<?> schedule(Pool pool, Runnable work) throws InterruptedException { throw new UnsupportedOperationException("Day 11"); }
    static boolean awaitWorkers(Pool pool, long millis) throws InterruptedException { throw new UnsupportedOperationException("Day 11"); }
}
