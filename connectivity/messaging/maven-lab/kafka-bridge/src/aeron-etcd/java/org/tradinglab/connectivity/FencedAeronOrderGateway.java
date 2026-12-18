package org.tradinglab.connectivity;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.etcd.jetcd.Client;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;
import org.tradinglab.exchange.EtcdOrderJournal;

/** Runs one local Aeron order gateway after its etcd election and journal replay complete. */
public final class FencedAeronOrderGateway {
    private static final String CHANNEL = "aeron:ipc?term-length=64k";
    private static final String HOLD = "--hold-after-commit";

    private FencedAeronOrderGateway() {}

    public static void main(String[] args) throws Exception {
        if (args.length < 6 || args.length > 7 || (args.length == 7 && !HOLD.equals(args[6]))) {
            throw new IllegalArgumentException("Use <etcd URI> <day41-namespace> <node> "
                    + "<Aeron directory> <request stream> <reply stream> [--hold-after-commit]");
        }
        var endpoint = EtcdOrderJournal.endpoint(args[0]);
        String directory = Path.of(args[3]).toAbsolutePath().normalize().toString();
        int requests = Integer.parseInt(args[4]);
        int replies = Integer.parseInt(args[5]);
        if (requests < 1 || replies < 1 || requests == replies) {
            throw new IllegalArgumentException("Use distinct positive Aeron stream IDs");
        }
        try (var client = Client.builder().endpoints(endpoint).build()) {
            var primary = EtcdOrderJournal.elect(client, args[1], args[2]);
            try (var flow = primary.flow()) {
                serve(flow, primary.epoch(), directory, requests, replies, args.length == 7);
            }
        }
    }

    private static void serve(DurableOrderFlow owner, long epoch, String directory, int requests, int replies,
                              boolean hold) throws Exception {
        try (var aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(directory));
                var repliesOut = aeron.addPublication(CHANNEL, replies)) {
            var bridge = wire(owner, repliesOut, receipt -> beforeReply(owner, receipt, hold));
            try (var requestsIn = aeron.addSubscription(CHANNEL, requests)) {
                System.out.println("AERON_STATE " + owner.balances().get(5, TimeUnit.SECONDS));
                System.out.println("AERON_READY " + epoch);
                while (!Thread.currentThread().isInterrupted()) {
                    if (requestsIn.poll(bridge, 8) == 0) {
                        Thread.sleep(1);
                    }
                }
            }
        }
    }

    private static AeronVenueFlow wire(DurableOrderFlow owner, Publication replies, Consumer<Receipt> beforeReply) {
        // TODO Day 41: give the elected and replayed order owner to the Day 28 Aeron bridge.
        // Use a fresh node-local ITCH book and keep the observer at the durable receipt boundary.
        throw new UnsupportedOperationException("Day 41 wire elected order owner to Aeron");
    }

    private static void beforeReply(DurableOrderFlow owner, Receipt receipt, boolean hold) {
        try {
            System.out.println("AERON_RECEIPT " + DurableOrderGateway.receiptLine(receipt)
                    + " " + owner.balances().get(5, TimeUnit.SECONDS));
            if (hold) {
                new CountDownLatch(1).await();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException unavailable) {
            throw new IllegalStateException("Could not record venue state before reply", unavailable);
        }
    }
}
