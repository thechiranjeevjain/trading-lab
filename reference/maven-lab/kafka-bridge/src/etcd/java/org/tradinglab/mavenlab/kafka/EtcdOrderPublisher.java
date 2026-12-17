package org.tradinglab.mavenlab.kafka;

import io.etcd.jetcd.Client;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;
import org.tradinglab.exchange.EtcdOrderJournal;

import java.net.URI;
import java.util.List;

/** Publishes a committed etcd snapshot in a process separate from the order gateway. */
public final class EtcdOrderPublisher {
    private EtcdOrderPublisher() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 5) throw new IllegalArgumentException(
                "Use <broker host:port> <topic> <etcd URI> <day41-namespace> <stable source id>");
        OrderKafkaBridge.validateDestination(args[0], args[1]);
        OrderKafkaBridge.validateSource(args[4]);
        publishCommitted(args[0], args[1], EtcdOrderJournal.endpoint(args[2]), args[3], args[4]);
    }

    private static void publishCommitted(String broker, String topic, URI endpoint, String namespace, String source)
            throws Exception {
        List<Receipt> receipts;
        try (var client = Client.builder().endpoints(endpoint).build()) {
            receipts = EtcdOrderJournal.committedReceipts(client, namespace);
        }
        OrderKafkaBridge.publishReceipts(broker, topic, source, receipts);
    }
}
