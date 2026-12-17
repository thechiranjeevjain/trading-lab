package org.tradinglab.connectivity;

import io.etcd.jetcd.Client;
import org.tradinglab.exchange.EtcdOrderJournal;

import java.io.IOException;

/** Starts a waiting candidate and opens the Day 41 gateway only after election and replay. */
public final class FencedOrderGateway {
    private FencedOrderGateway() {}

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 3 || args.length > 4 || (args.length == 4 && !"--hold-after-commit".equals(args[3]))) {
            throw new IllegalArgumentException(
                    "usage: FencedOrderGateway <etcd URI> <day41-namespace> <node> [--hold-after-commit]");
        }
        var endpoint = EtcdOrderJournal.endpoint(args[0]);
        try (var client = Client.builder().endpoints(endpoint).build()) {
            var primary = EtcdOrderJournal.elect(client, args[1], args[2]);
            try (var flow = primary.flow()) {
                System.out.println("PRIMARY " + primary.epoch() + " " + primary.leaseId());
                DurableOrderGateway.run(flow, args.length == 4);
            }
        }
    }
}
