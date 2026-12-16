package org.tradinglab.application;

import java.util.*;
import java.util.function.Function;
import org.tradinglab.common.Market.Order;

public final class OrderEndpoint {
    private OrderEndpoint() {}
    public record Reply(int status,String result) {}
    public record Recorded(Order order,Reply reply) {}
    public static final class Boundary {
        final Map<String,Recorded> results = new HashMap<>();
    }
    public static Reply submit(Boundary boundary,String key,Order order,Function<Order,String> handler) {
        if (key == null || key.isBlank() || order == null) return new Reply(400,"invalid order or key");
        synchronized (boundary) {
            var seen = boundary.results.get(key);
            if (seen != null) return seen.order().equals(order) ? seen.reply() : new Reply(409,"key conflict");
            var result = new Reply(202,handler.apply(order));
            boundary.results.put(key,new Recorded(order,result));
            return result;
        }
    }
}
