package org.tradinglab.mavenlab.kafka;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.tradinglab.mavenlab.core.Order;
import org.tradinglab.mavenlab.core.OrderAccepted;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class OrderInboxTest {
    @Test
    void persistsOneEffectAcrossRestartAndRejectsAConflict(@TempDir Path directory) throws Exception {
        var event = new OrderAccepted(new Order("day41-7", 5));
        try (var inbox = OrderInbox.open(directory)) {
            assertTrue(inbox.apply(event));
            assertFalse(inbox.apply(event));
            assertEquals(1, inbox.count());
            assertEquals(5, inbox.units());
        }
        Path file = directory.resolve("applied-orders.log");
        byte[] committed = Files.readAllBytes(file);
        try (var inbox = OrderInbox.open(directory)) {
            assertFalse(inbox.apply(event));
            assertThrows(IllegalArgumentException.class,
                    () -> inbox.apply(new OrderAccepted(new Order("day41-7", 6))));
            assertEquals(1, inbox.count());
            assertEquals(5, inbox.units());
        }
        assertArrayEquals(committed, Files.readAllBytes(file));
        try (var inbox = OrderInbox.open(directory)) {
            assertTrue(inbox.apply(new OrderAccepted(new Order("day41-8", 3))));
            assertEquals(2, inbox.count());
            assertEquals(8, inbox.units());
        }
    }
}
