package org.tradinglab.mavenlab.consumer;

import org.tradinglab.mavenlab.core.OrderAccepted;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;

public final class ConsumerMain {
    private static final int MAX_EVENT_BYTES = 128;

    private ConsumerMain() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 0) throw new IllegalArgumentException("consumer takes no arguments");
        long pid = ProcessHandle.current().pid();
        try (var listener = new ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"))) {
            listener.setSoTimeout(20_000);
            System.out.printf("READY port=%d pid=%d%n", listener.getLocalPort(), pid);
            try (var connection = listener.accept()) {
                connection.setSoTimeout(3_000);
                byte[] bytes = connection.getInputStream().readNBytes(MAX_EVENT_BYTES + 1);
                if (bytes.length == 0 || bytes.length > MAX_EVENT_BYTES || bytes[bytes.length - 1] != '\n') {
                    throw new IllegalArgumentException("incomplete or oversized event");
                }
                var line = new String(bytes, 0, bytes.length - 1, StandardCharsets.US_ASCII);
                consume(OrderAccepted.decode(line));
            }
        }
    }

    public static void consume(OrderAccepted event) {
        var order = event.order();
        System.out.printf("CONSUME id=%s units=%d pid=%d%n", order.id(), order.units(),
                ProcessHandle.current().pid());
    }
}
