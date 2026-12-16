package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public final class TaskGraph {
    private TaskGraph() {}
    public record Job(Set<String> dependencies, Callable<Void> action) {}
    public enum Outcome { DONE, FAILED, BLOCKED }
    public static List<String> order(Map<String,Set<String>> dependencies) { throw new UnsupportedOperationException("Day 12"); }
    public static Map<String,Outcome> run(Map<String,Job> jobs, int parallelism) throws InterruptedException {
        throw new UnsupportedOperationException("Day 12");
    }
    public static ReadWriteLock fairAccess() { throw new UnsupportedOperationException("Day 12"); }
}
