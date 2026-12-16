package org.tradinglab.adapter.bench;

import com.lmax.disruptor.BlockingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import org.openjdk.jmh.annotations.*;
import org.tradinglab.concurrency.SpscRing;
import java.util.concurrent.*;
import java.util.concurrent.locks.LockSupport;

@State(Scope.Thread)
@BenchmarkMode({Mode.SampleTime, Mode.Throughput})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(2)
@Warmup(iterations = 3,time = 1)
@Measurement(iterations = 5,time = 1)
public class HandoffBenchmark {
    @Param({"monitor","queue","ring","disruptor"}) public String mode;

    public static class Slot {
        Runnable command;
    }

    private Thread worker;
    private ArrayBlockingQueue<Runnable> queue;
    private SpscRing.Ring<Runnable> ring;
    private Disruptor<Slot> disruptor;
    private long count;

    @Setup(Level.Trial)
    public void setup() {
        var factory = Thread.ofPlatform().daemon().name("jmh-handoff-worker").factory();
        switch (mode) {
            case "monitor" -> {}
            case "queue" -> {
                queue = new ArrayBlockingQueue<>(1024);
                worker = factory.newThread(() -> {
                    try {
                        while (!Thread.currentThread().isInterrupted()) queue.take().run();
                    } catch (InterruptedException stopped) { Thread.currentThread().interrupt(); }
                });
                worker.start();
            }
            case "ring" -> {
                ring = new SpscRing.Ring<>(1024);
                worker = factory.newThread(() -> {
                    while (!Thread.currentThread().isInterrupted()) {
                        var item = ring.poll();
                        if (item.isPresent()) item.orElseThrow().run();
                        else LockSupport.park();
                    }
                });
                worker.start();
            }
            case "disruptor" -> {
                disruptor = new Disruptor<>(Slot::new,1024,factory,ProducerType.SINGLE,new BlockingWaitStrategy());
                disruptor.handleEventsWith((slot,sequence,endOfBatch) -> {
                    var command = slot.command;
                    slot.command = null;
                    command.run();
                });
                disruptor.start();
            }
            default -> throw new IllegalArgumentException(mode);
        }
    }

    @Benchmark
    public long completedOperation() throws Exception {
        if ("monitor".equals(mode)) {
            synchronized (this) { return ++count; }
        }
        var result = new CompletableFuture<Long>();
        Runnable operation = () -> result.complete(++count);
        switch (mode) {
            case "queue" -> queue.put(operation);
            case "ring" -> {
                if (!ring.offer(operation)) throw new IllegalStateException("one in flight");
                LockSupport.unpark(worker);
            }
            case "disruptor" -> disruptor.getRingBuffer().publishEvent((event,seq) -> event.command = operation);
            default -> throw new IllegalStateException(mode);
        }
        return result.get(3,TimeUnit.SECONDS);
    }

    @TearDown(Level.Trial)
    public void close() throws InterruptedException, com.lmax.disruptor.TimeoutException {
        if (worker != null) {
            worker.interrupt();
            worker.join(3000);
            if (worker.isAlive()) throw new IllegalStateException("worker leaked");
        }
        if (disruptor != null) disruptor.shutdown(3,TimeUnit.SECONDS);
    }
}
