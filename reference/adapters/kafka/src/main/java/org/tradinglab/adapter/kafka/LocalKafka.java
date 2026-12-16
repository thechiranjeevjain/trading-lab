package org.tradinglab.adapter.kafka;

import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.*;
import org.tradinglab.connectivity.TradeProjection;
import org.tradinglab.connectivity.TradeProjection.Event;
import org.tradinglab.storage.ChunkStore;
import org.tradinglab.storage.Journal;

import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

public final class LocalKafka {
    private LocalKafka() {}

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && "publish".equals(args[0])) {
            publish(Path.of(args[1]));
        } else if (args.length == 1 && "read".equals(args[0])) {
            read();
        } else {
            throw new IllegalArgumentException("publish <committed lab WAL> or read");
        }
    }

    private static final String BROKER = "127.0.0.1:9092";
    private static final String TOPIC = "tradinglab-inventory";

    static String encode(Event event) {
        if (event.eventId() == null || !event.eventId().matches("[a-f0-9]{64}-[1-9][0-9]*")
                || !"EUR/USD".equals(event.symbol())) throw new IllegalArgumentException("invalid lab event");
        return event.eventId() + "," + event.symbol() + "," + event.delta();
    }

    static Event decode(String text) {
        String[] fields = text.split(",",-1);
        if (fields.length != 3) throw new IllegalArgumentException("invalid lab event");
        var event = new Event(fields[0],fields[1],Long.parseLong(fields[2]));
        encode(event);
        return event;
    }

    static void publish(Path file) throws Exception {
        if (!Files.isRegularFile(file) || Files.size(file) > 4 * 1024 * 1024) throw new IllegalArgumentException();
        var journal = Journal.read(file);
        if (journal.truncated() || journal.events().isEmpty()) throw new IllegalArgumentException("use a committed lab journal");
        String runId = ChunkStore.digest(Files.readAllBytes(file));
        var config = Map.<String,Object>of(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,BROKER,
                ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG,true,ProducerConfig.MAX_BLOCK_MS_CONFIG,5000,
                ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG,5000,ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG,10000);
        try (var producer = new KafkaProducer<>(config,new StringSerializer(),new StringSerializer())) {
            for (var event : journal.events()) {
                String payload = encode(new Event(runId + "-" + event.seq(),"EUR/USD",event.delta()));
                // Deliberate repeated business event through distinct Kafka records.
                for (int send=0;send<2;send++) {
                    var metadata = producer.send(new ProducerRecord<>(TOPIC,"EUR/USD",payload)).get(12,TimeUnit.SECONDS);
                    System.out.println("published seq=" + event.seq() + " offset=" + metadata.offset());
                }
            }
        }
    }

    static void read() {
        var config = Map.<String,Object>of(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,BROKER,
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,false,ConsumerConfig.DEFAULT_API_TIMEOUT_MS_CONFIG,5000);
        var partition = new TopicPartition(TOPIC,0);
        try (var consumer = new KafkaConsumer<>(config,new StringDeserializer(),new StringDeserializer())) {
            consumer.assign(List.of(partition));
            consumer.seek(partition,0);
            var view = new TradeProjection.View();
            int duplicates = 0;
            long watermark = consumer.endOffsets(List.of(partition),Duration.ofSeconds(5)).get(partition);
            long started = System.nanoTime();
            while (TradeProjection.nextOffset(view) < watermark) {
                if (System.nanoTime()-started >= TimeUnit.SECONDS.toNanos(10)) throw new IllegalStateException("consumer timeout");
                for (var record : consumer.poll(Duration.ofMillis(350))) {
                    if (record.offset() >= watermark) break;
                    if (!TradeProjection.apply(view,record.offset(),decode(record.value()))) duplicates++;
                }
            }
            System.out.println("nextOffset=" + TradeProjection.nextOffset(view)
                    + " position=" + TradeProjection.position(view,"EUR/USD") + " businessDuplicates=" + duplicates);
        }
    }
}
