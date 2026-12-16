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
    public static synchronized long promote(Resource resource) { throw new UnsupportedOperationException("Day 30"); }
    public static Result apply(Resource resource,long epoch,String key,long delta) { throw new UnsupportedOperationException("Day 30"); }
}
