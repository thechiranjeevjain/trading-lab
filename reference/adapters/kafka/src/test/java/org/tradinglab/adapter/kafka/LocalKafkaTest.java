package org.tradinglab.adapter.kafka;

import org.junit.jupiter.api.Test;
import org.tradinglab.connectivity.TradeProjection.Event;
import static org.junit.jupiter.api.Assertions.*;

class LocalKafkaTest {
    @Test void checksPinnedSyntheticEventWireContract() {
        var event = new Event("a".repeat(64) + "-1","EUR/USD",-10);
        assertEquals(event,LocalKafka.decode(LocalKafka.encode(event)));
        assertThrows(IllegalArgumentException.class,() -> LocalKafka.decode("x,EUR/USD,+1"));
        assertThrows(IllegalArgumentException.class,() -> LocalKafka.decode("a".repeat(64) + "-1,USD/JPY,1"));
    }
}
