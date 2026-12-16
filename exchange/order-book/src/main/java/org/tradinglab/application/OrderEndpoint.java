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
        throw new UnsupportedOperationException("Day 24");
    }
}
