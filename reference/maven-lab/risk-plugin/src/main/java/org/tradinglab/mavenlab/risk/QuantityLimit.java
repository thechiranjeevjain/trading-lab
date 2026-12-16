package org.tradinglab.mavenlab.risk;

import org.tradinglab.mavenlab.core.Order;
import org.tradinglab.mavenlab.core.RiskPolicy;

public final class QuantityLimit implements RiskPolicy {
    private static final long MAX_UNITS = 10;

    @Override
    public boolean permits(Order order) {
        boolean approved = order.units() <= MAX_UNITS;
        System.out.printf("SYNC_RISK id=%s pid=%d thread=%s approved=%s%n", order.id(),
                ProcessHandle.current().pid(), Thread.currentThread().getName(), approved);
        return approved;
    }
}
