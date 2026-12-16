package org.tradinglab.mavenlab.runtime;

import org.tradinglab.mavenlab.core.Order;
import org.tradinglab.mavenlab.core.OrderAccepted;
import org.tradinglab.mavenlab.core.RiskPolicy;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

public final class OrderRuntime {
    private final RiskPolicy risk;
    private final Executor worker;
    private final Consumer<OrderAccepted> publisher;

    public OrderRuntime(RiskPolicy risk, Executor worker, Consumer<OrderAccepted> publisher) {
        this.risk = Objects.requireNonNull(risk);
        this.worker = Objects.requireNonNull(worker);
        this.publisher = Objects.requireNonNull(publisher);
    }

    public CompletableFuture<Boolean> submit(Order order) {
        if (!risk.permits(order)) return CompletableFuture.completedFuture(false);
        var event = new OrderAccepted(order);
        return CompletableFuture.supplyAsync(() -> {
            publisher.accept(event);
            return true;
        }, worker);
    }
}
