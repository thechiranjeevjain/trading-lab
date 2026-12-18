package org.tradinglab.connectivity;

import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.exchange.DurableOrderFlow.Command;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;

/** Loopback gateway for the Day 41 process lab. Each connection carries one command. */
public final class DurableOrderGateway {
    private static final String HOLD_AFTER_COMMIT = "--hold-after-commit";

    private DurableOrderGateway() {}

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 1 || args.length > 2 || (args.length == 2 && !HOLD_AFTER_COMMIT.equals(args[1]))) {
            throw new IllegalArgumentException("usage: DurableOrderGateway <lab directory> [--hold-after-commit]");
        }
        try (var flow = DurableOrderFlow.open(Path.of(args[0]))) {
            run(flow, args.length == 2);
        }
    }

    static void run(DurableOrderFlow flow, boolean hold) throws IOException, InterruptedException {
        try (var listener = new ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"))) {
            System.out.println("READY " + listener.getLocalPort());
            while (true) {
                var client = listener.accept();
                try (client) {
                    if (!serve(flow, client, hold)) return;
                } catch (SocketTimeoutException | SocketException disconnected) {
                    // Each new connection gets its own request and response.
                }
            }
        }
    }

    private static boolean serve(DurableOrderFlow flow, Socket client, boolean hold)
            throws IOException, InterruptedException {
        client.setSoTimeout(5_000);
        String reply;
        try {
            String line = readCommand(client.getInputStream());
            if ("STATE".equals(line)) {
                var state = flow.balances().get();
                reply = "STATE " + state.sequence() + " " + state.fills() + " " + state.buyerCash()
                        + " " + state.buyerUnits() + " " + state.sellerCash() + " " + state.sellerUnits();
            } else {
                String[] fields = line.split(" ", -1);
                if (fields.length != 4 || !"ORDER".equals(fields[0])) {
                    throw new IllegalArgumentException("expected ORDER id limitTicks units");
                }
                var command = new Command(Long.parseLong(fields[1]), Long.parseLong(fields[2]),
                        Long.parseLong(fields[3]));
                var receipt = flow.submit(command).get();
                reply = receiptLine(receipt);
                if (hold) {
                    System.out.println("COMMITTED " + reply);
                    new CountDownLatch(1).await();
                }
            }
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            reply = "REJECT invalid command";
        } catch (ExecutionException failure) {
            switch (failure.getCause()) {
                case DurableOrderFlow.Fenced fenced -> reply = "FENCED";
                case IllegalArgumentException rejected -> reply = "REJECT " + rejected.getMessage();
                default -> throw new IOException("order owner stopped; restart and replay", failure.getCause());
            }
        }
        client.getOutputStream().write((reply + "\n").getBytes(StandardCharsets.US_ASCII));
        return !"FENCED".equals(reply);
    }

    static String receiptLine(Receipt receipt) {
        return "RECEIPT " + receipt.sequence() + " " + receipt.commandId() + " "
                + receipt.fillTicks() + " " + receipt.filledUnits();
    }

    private static String readCommand(InputStream input) throws IOException {
        var line = new StringBuilder();
        while (line.length() < 128) {
            int value = input.read();
            if (value == '\n') return line.toString();
            if (value < 32 || value > 126) throw new IllegalArgumentException("invalid command line");
            line.append((char) value);
        }
        throw new IllegalArgumentException("command line too long");
    }
}
