package org.tradinglab.common;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.common.Market.*;

@Timeout(10)
class Day01ExerciseTest {
    @Test void validOrderAndTradePreserveUnits() {
        var order = new Order("o1", "EUR/USD", Side.BUY, 110_025, 100);
        assertEquals(11_002_500, quoteTickUnits(order.ticks(), order.units()));
        assertEquals(100, new Trade(1, "o1", "o2", 110_025, 100).units());
    }

    @Test void rejectsMalformedOrdersAndTrades() {
        assertThrows(IllegalArgumentException.class, () -> new Order(" ", "EUR/USD", Side.SELL, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Order("X", "eurusd", Side.BUY, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Order("X", "EUR/USD", null, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Order("X", "EUR/USD", Side.BUY, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Trade(0, "a", "b", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Trade(1, "a", "a", 1, 1));
    }

    @Test void doesNotWrapExposure() {
        assertThrows(ArithmeticException.class, () -> quoteTickUnits(Long.MAX_VALUE, 2));
        assertThrows(ArithmeticException.class, () -> new Order("x", "EUR/USD", Side.BUY, Long.MAX_VALUE, 2));
    }
}
