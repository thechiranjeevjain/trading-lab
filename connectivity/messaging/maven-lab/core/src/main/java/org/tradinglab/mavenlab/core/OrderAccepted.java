package org.tradinglab.mavenlab.core;

public record OrderAccepted(Order order) {
    private static final String KIND = "ORDER_ACCEPTED/1";

    public String encode() {
        return KIND + " " + order.id() + " " + order.units() + "\n";
    }

    public static OrderAccepted decode(String line) {
        var fields = line.split(" ", -1);
        if (fields.length != 3 || !KIND.equals(fields[0])) {
            throw new IllegalArgumentException("Expected a version 1 order event");
        }
        return new OrderAccepted(new Order(fields[1], Long.parseLong(fields[2])));
    }
}
