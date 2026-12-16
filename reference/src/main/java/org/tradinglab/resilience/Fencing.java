package org.tradinglab.resilience;

import java.util.*;

public final class Fencing {
    private Fencing() {}
    public record Result(String request,long delta,long total) {}
    public static final class Resource {
        long epoch;
        long total;
        final Map<String,Result> receipts = new HashMap<>();
    }
    public static long promote(Resource resource) {
        synchronized (resource) { return resource.epoch = Math.incrementExact(resource.epoch); }
    }

    public static Result apply(Resource resource,long epoch,String key,long delta) {
        synchronized (resource) {
            if (epoch <= 0 || epoch != resource.epoch) throw new IllegalStateException("stale writer");
            if (key == null || key.isBlank()) throw new IllegalArgumentException();
            var receipt = resource.receipts.get(key);
            if (receipt != null) {
                if (receipt.delta() != delta) throw new IllegalArgumentException("conflicting retry");
                return receipt;
            }
            resource.total = Math.addExact(resource.total,delta);
            receipt = new Result(key,delta,resource.total);
            resource.receipts.put(key,receipt);
            return receipt;
        }
    }
}
