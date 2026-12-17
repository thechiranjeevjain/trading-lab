package org.tradinglab.mavenlab.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.mavenlab.consumer.ConsumerMain;
import org.tradinglab.mavenlab.core.Order;
import org.tradinglab.mavenlab.core.OrderAccepted;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public final class OrderKafkaBridge {
    private static final Duration POLL = Duration.ofMillis(400);
    private static final Duration METADATA_TIMEOUT = Duration.ofSeconds(8);
    private static final long READ_DEADLINE = TimeUnit.SECONDS.toNanos(20);

    private OrderKafkaBridge() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 5) throw new IllegalArgumentException(
                "Use publish <host:port> <topic> <exchange dir> <source id>, or "
                        + "consume <host:port> <topic> <inbox dir> <normal|crash-after-save>");
        String broker = args[1];
        String topic = args[2];
        validateDestination(broker, topic);
        Path directory = Path.of(args[3]).toAbsolutePath();
        switch (args[0]) {
            case "publish" -> publish(broker, topic, directory, args[4]);
            case "consume" -> {
                if (!List.of("normal", "crash-after-save").contains(args[4])) {
                    throw new IllegalArgumentException("invalid consumer mode");
                }
                consume(broker, topic, directory, "crash-after-save".equals(args[4]));
            }
            default -> throw new IllegalArgumentException("expected publish or consume");
        }
    }

    static void validateDestination(String broker, String topic) {
        if (!topic.matches("tradinglab-orders-[a-z0-9-]{1,50}")) {
            throw new IllegalArgumentException("use a dedicated tradinglab-orders-* topic");
        }
        if (!broker.matches("127\\.0\\.0\\.1:[1-9][0-9]{0,4}")
                || Integer.parseInt(broker.substring(broker.indexOf(':') + 1)) > 65535) {
            throw new IllegalArgumentException("use a loopback lab broker");
        }
    }

    static void validateSource(String source) {
        if (!source.matches("[a-z0-9-]{1,19}")) throw new IllegalArgumentException("invalid stable source ID");
    }

    private static void publish(String broker, String topic, Path directory, String source) throws Exception {
        validateSource(source);
        if (!Files.isRegularFile(directory.resolve(DurableOrderFlow.JOURNAL))) {
            throw new IllegalArgumentException("use a recovered Day 41 journal");
        }
        List<DurableOrderFlow.Receipt> receipts;
        try (var orderFlow = DurableOrderFlow.open(directory)) {
            receipts = orderFlow.committedReceipts().get(5, TimeUnit.SECONDS);
        }
        publishReceipts(broker, topic, source, receipts);
    }

    static void publishReceipts(String broker, String topic, String source, List<DurableOrderFlow.Receipt> receipts)
            throws Exception {
        try (var producer = new KafkaProducer<>(producerConfig(broker),
                new StringSerializer(), new StringSerializer())) {
            if (producer.partitionsFor(topic).size() != 1) throw new IllegalArgumentException("use one partition");
            for (var receipt : receipts) {
                var event = new OrderAccepted(new Order(source + "-" + receipt.commandId(), receipt.filledUnits()));
                var sent = producer.send(new ProducerRecord<>(topic, 0, event.order().id(), event.encode()))
                        .get(12, TimeUnit.SECONDS);
                System.out.printf("PUBLISHED id=%s seq=%d offset=%d%n",
                        event.order().id(), receipt.sequence(), sent.offset());
            }
        }
    }

    static Map<String, Object> producerConfig(String broker) {
        return Map.of(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, broker,
                ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true,
                ProducerConfig.MAX_BLOCK_MS_CONFIG, 8_000,
                ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 5_000,
                ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 10_000);
    }

    private static void consume(String broker, String topic, Path directory, boolean crashAfterSave)
            throws Exception {
        var config = Map.<String, Object>of(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker,
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false,
                ConsumerConfig.ALLOW_AUTO_CREATE_TOPICS_CONFIG, false,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "none",
                ConsumerConfig.REQUEST_TIMEOUT_MS_CONFIG, 5_000,
                ConsumerConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, 8_000);
        var partition = new TopicPartition(topic, 0);
        try (var inbox = OrderInbox.open(directory);
             var consumer = new KafkaConsumer<>(config, new StringDeserializer(), new StringDeserializer())) {
            if (consumer.partitionsFor(topic, METADATA_TIMEOUT).size() != 1) {
                throw new IllegalArgumentException("use one partition");
            }
            consumer.assign(List.of(partition));
            long first = consumer.beginningOffsets(List.of(partition), METADATA_TIMEOUT).get(partition);
            if (first != 0) throw new IllegalStateException("replay requires the original log prefix");
            consumer.seek(partition, first);
            long end = consumer.endOffsets(List.of(partition), METADATA_TIMEOUT).get(partition);
            long next = first;
            long duplicates = 0;
            long started = System.nanoTime();
            while (next < end) {
                if (System.nanoTime() - started >= READ_DEADLINE) throw new IllegalStateException("replay timed out");
                for (var record : consumer.poll(POLL)) {
                    if (record.offset() >= end) break;
                    if (record.offset() != next) throw new IllegalStateException("Kafka offset gap");
                    var event = OrderAccepted.decode(record.value().stripTrailing());
                    if (!event.order().id().equals(record.key())) throw new IllegalArgumentException("Kafka key mismatch");
                    if (inbox.apply(event)) {
                        if (crashAfterSave) Runtime.getRuntime().halt(23);
                        ConsumerMain.consume(event);
                    } else {
                        duplicates++;
                    }
                    next++;
                }
            }
            System.out.printf("REPLAY nextOffset=%d duplicates=%d effects=%d units=%d%n",
                    next, duplicates, inbox.count(), inbox.units());
        }
    }
}
