package org.tradinglab;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.SplittableRandom;

public final class Baseline {
    private Baseline() {}

    public static long[] syntheticTicks(long seed) {
        var random = new SplittableRandom(seed);
        return new long[]{110_000 + random.nextInt(10),110_010 + random.nextInt(10)};
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 0 || "smoke".equals(args[0])) {
            var ticks = syntheticTicks(42);
            if (ticks[0] >= ticks[1]) throw new IllegalStateException("crossed baseline");
            System.out.printf("BASELINE OK seed=42 EUR/USD bid=%d ask=%d learner scaffold%n",ticks[0],ticks[1]);
            return;
        }
        if (!"serve".equals(args[0])) throw new IllegalArgumentException("use smoke or serve");
        String bind = System.getenv().getOrDefault("TRADINGLAB_BIND", "127.0.0.1");
        int port = Integer.parseInt(System.getenv().getOrDefault("TRADINGLAB_PORT", "8080"));
        long boots = recordBoot(System.getenv("TRADINGLAB_STATE"));
        var server = HttpServer.create(new InetSocketAddress(bind,port),16);
        get(server,"/live","text/plain","alive\n");
        get(server,"/ready","text/plain","ready learner scaffold\n");
        get(server,"/metrics","text/plain; version=0.0.4","# TYPE tradinglab_boots_total counter\ntradinglab_boots_total " + boots + "\n");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(2),"lab-stop"));
        server.start();
        System.out.println("TradingLab learner scaffold port=" + server.getAddress().getPort() + " boots=" + boots);
    }

    static void get(HttpServer server,String route,String mime,String response) {
        server.createContext(route,exchange -> {
            try (exchange) {
                if (!exchange.getRequestURI().getPath().equals(route)) {
                    exchange.sendResponseHeaders(404,-1);
                } else if (!exchange.getRequestMethod().equals("GET")) {
                    exchange.getResponseHeaders().set("Allow","GET");
                    exchange.sendResponseHeaders(405,-1);
                } else {
                    byte[] body = response.getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type",mime);
                    exchange.sendResponseHeaders(200,body.length);
                    exchange.getResponseBody().write(body);
                }
            }
        });
    }

    static long recordBoot(String supplied) throws IOException {
        if (supplied == null || supplied.isBlank()) return 1;
        var directory = Path.of(supplied);
        Files.createDirectories(directory);
        var counter = directory.resolve("boots");
        long next = Files.exists(counter) ? Math.incrementExact(Long.parseLong(Files.readString(counter).trim())) : 1;
        var scratch = Files.createTempFile(directory,".boot-",".tmp");
        try {
            Files.writeString(scratch,Long.toString(next));
            try (var channel = FileChannel.open(scratch,StandardOpenOption.WRITE)) { channel.force(true); }
            Files.move(scratch,counter,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            return next;
        } finally { Files.deleteIfExists(scratch); }
    }
}
