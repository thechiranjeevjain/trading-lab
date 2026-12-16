package org.tradinglab.mavenlab.core;

@FunctionalInterface
public interface RiskPolicy {
    boolean permits(Order order);
}
