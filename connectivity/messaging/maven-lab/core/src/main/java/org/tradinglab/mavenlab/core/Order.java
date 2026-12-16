package org.tradinglab.mavenlab.core;

public record Order(String id, long units) {
    public Order {
        if (id == null || !id.matches("[A-Za-z0-9_-]{1,40}") || units <= 0) {
            throw new IllegalArgumentException("Use a short order ID and a positive quantity");
        }
    }
}
