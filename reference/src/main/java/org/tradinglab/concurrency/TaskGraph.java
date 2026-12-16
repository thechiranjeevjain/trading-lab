package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public final class TaskGraph {
    private TaskGraph() {}
    public record Job(Set<String> dependencies, Callable<Void> action) {}
    public enum Outcome { DONE, FAILED, BLOCKED }
    public static List<String> order(Map<String,Set<String>> dependencies) {
        var next = new HashMap<String,List<String>>();
        var indegree = new HashMap<String,Integer>();
        var ready = new PriorityQueue<String>();
        dependencies.forEach((name,parents) -> {
            indegree.put(name,parents.size());
            if (parents.isEmpty()) ready.add(name);
            for (String parent : parents) {
                if (!dependencies.containsKey(parent)) throw new IllegalArgumentException("unknown parent");
                next.computeIfAbsent(parent,ignored -> new ArrayList<>()).add(name);
            }
        });
        var result = new ArrayList<String>();
        while (!ready.isEmpty()) {
            String name = ready.remove();
            result.add(name);
            for (String dependent : next.getOrDefault(name,List.of())) {
                if (indegree.merge(dependent,-1,Integer::sum) == 0) ready.add(dependent);
            }
        }
        if (result.size() != dependencies.size()) throw new IllegalArgumentException("cycle");
        return List.copyOf(result);
    }

    public static Map<String,Outcome> run(Map<String,Job> jobs, int parallelism) throws InterruptedException {
        if (parallelism <= 0) throw new IllegalArgumentException();
        var dependencies = new HashMap<String,Set<String>>();
        jobs.forEach((name,job) -> dependencies.put(name,job.dependencies()));
        var pending = new LinkedHashSet<>(order(dependencies));
        var outcome = new HashMap<String,Outcome>();
        var executor = Executors.newFixedThreadPool(parallelism);
        var completions = new ExecutorCompletionService<Map.Entry<String,Outcome>>(executor);
        int running = 0;
        try {
            while (!pending.isEmpty() || running > 0) {
                var names = pending.iterator();
                while (names.hasNext()) {
                    String name = names.next();
                    var parents = dependencies.get(name);
                    if (!outcome.keySet().containsAll(parents)) continue;
                    if (parents.stream().anyMatch(p -> outcome.get(p) != Outcome.DONE)) {
                        outcome.put(name,Outcome.BLOCKED);
                    } else {
                        if (running == parallelism) continue;
                        completions.submit(() -> {
                            try {
                                jobs.get(name).action().call();
                                return Map.entry(name,Outcome.DONE);
                            } catch (Exception failure) {
                                return Map.entry(name,Outcome.FAILED);
                            }
                        });
                        running++;
                    }
                    names.remove();
                }
                if (running > 0) {
                    var result = completions.take().get();
                    outcome.put(result.getKey(),result.getValue());
                    running--;
                }
            }
            return Map.copyOf(outcome);
        } catch (ExecutionException error) {
            throw new IllegalStateException(error.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    public static ReadWriteLock fairAccess() {
        return new ReentrantReadWriteLock(true);
    }
}
