package org.tradinglab.mavenlab.runnable;

import org.tradinglab.mavenlab.core.Order;
import org.tradinglab.mavenlab.core.OrderAccepted;
import org.tradinglab.mavenlab.core.RiskPolicy;
import org.tradinglab.mavenlab.runtime.OrderRuntime;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ServiceLoader;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class OrderMain {
    private OrderMain() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("usage: <consumer port> <order id> <units>");
        int port = Integer.parseInt(args[0]);
        if (port < 1 || port > 65535) throw new IllegalArgumentException("invalid consumer port");
        var order = new Order(args[1], Long.parseLong(args[2]));
        var policy = loadRiskPolicy();
        try (var worker = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("event-publisher").factory())) {
            var runtime = new OrderRuntime(policy, worker, event -> publish(port, event));
            System.out.printf("SUBMIT id=%s pid=%d thread=%s%n", order.id(),
                    ProcessHandle.current().pid(), Thread.currentThread().getName());
            boolean approved = runtime.submit(order).get(5, TimeUnit.SECONDS);
            System.out.printf("RESULT id=%s status=%s%n", order.id(), approved ? "ACCEPTED" : "REJECTED");
        }
    }

    private static RiskPolicy loadRiskPolicy() {
        var providers = ServiceLoader.load(RiskPolicy.class).stream().toList();
        if (providers.size() != 1) {
            throw new IllegalStateException("Expected exactly one RiskPolicy provider in the runnable JAR");
        }
        return providers.getFirst().get();
    }

    private static void publish(int port, OrderAccepted event) {
        try (var socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", port), 2_000);
            socket.getOutputStream().write(event.encode().getBytes(StandardCharsets.US_ASCII));
        } catch (IOException failure) {
            throw new UncheckedIOException("Order event publish failed", failure);
        }
        System.out.printf("ASYNC_SEND id=%s pid=%d thread=%s%n", event.order().id(),
                ProcessHandle.current().pid(), Thread.currentThread().getName());
    }
}
