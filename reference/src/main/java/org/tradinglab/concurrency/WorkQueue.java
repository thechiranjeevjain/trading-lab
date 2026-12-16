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
    static <T> void enqueue(Queue<T> q, T item) throws InterruptedException {
        Objects.requireNonNull(item);
        q.lock.lockInterruptibly();
        try {
            while (!q.closed && q.items.size() == q.capacity) q.changed.await();
            if (q.closed) throw new RejectedExecutionException("closed");
            q.items.addLast(item);
            q.changed.signalAll();
        } finally {
            q.lock.unlock();
        }
    }

    static <T> Optional<T> dequeue(Queue<T> q) throws InterruptedException {
        q.lock.lockInterruptibly();
        try {
            while (q.items.isEmpty() && !q.closed) q.changed.await();
            if (q.items.isEmpty()) return Optional.empty();
            var value = q.items.removeFirst();
            q.changed.signalAll();
            return Optional.of(value);
        } finally {
            q.lock.unlock();
        }
    }

    static <T> void shutdown(Queue<T> q) {
        q.lock.lock();
        try {
            q.closed = true;
            q.changed.signalAll();
        } finally {
            q.lock.unlock();
        }
    }

    static void start(Pool pool, int size) {
        for (int i=0; i<size; i++) {
            Thread worker = Thread.ofPlatform().daemon().name("lab-worker-" + i).start(() -> {
                try {
                    for (var work = pool.queue.take(); work.isPresent(); work = pool.queue.take()) {
                        work.orElseThrow().run();
                        Thread.interrupted(); // isolate a task's interrupt flag from the next task
                    }
                } catch (InterruptedException stopping) {
                    Thread.currentThread().interrupt();
                }
            });
            pool.workers.add(worker);
        }
    }

    static Future<?> schedule(Pool pool, Runnable work) throws InterruptedException {
        var future = new FutureTask<>(work,null);
        pool.queue.put(future);
        return future;
    }

    static boolean awaitWorkers(Pool pool, long millis) throws InterruptedException {
        if (millis < 0) throw new IllegalArgumentException();
        long wait = TimeUnit.MILLISECONDS.toNanos(millis);
        long start = System.nanoTime();
        for (var worker : pool.workers) {
            if (worker == Thread.currentThread()) throw new IllegalStateException("worker cannot await its pool");
            long remaining = wait - (System.nanoTime() - start);
            if (worker.isAlive() && (remaining <= 0 || !worker.join(java.time.Duration.ofNanos(remaining)))) return false;
        }
        return true;
    }
}
