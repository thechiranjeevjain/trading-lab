package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.exchange.PriceLevels.*;

@Timeout(10)
class Day02ExerciseTest {
    @Test void composesPriceAndArrivalOrdering() {
        var book = new Book();
        assertTrue(best(book, Side.BUY).isEmpty());
        add(book, new Order("b1", "EUR/USD", Side.BUY, 100, 1));
        add(book, new Order("b2", "EUR/USD", Side.BUY, 102, 1));
        add(book, new Order("b3", "EUR/USD", Side.BUY, 102, 1));
        add(book, new Order("a1", "EUR/USD", Side.SELL, 108, 1));
        add(book, new Order("a2", "EUR/USD", Side.SELL, 105, 1));
        assertEquals(102, best(book, Side.BUY).orElseThrow());
        assertEquals(105, best(book, Side.SELL).orElseThrow());
        assertEquals(List.of("b2", "b3"), at(book, Side.BUY, 102).stream().map(Order::id).toList());
        assertThrows(UnsupportedOperationException.class, () -> at(book, Side.BUY, 102).clear());
    }

    @Test void badSymbolDoesNotReserveTheId() {
        var book = new Book();
        add(book, new Order("one", "EUR/USD", Side.BUY, 10, 1));
        assertThrows(IllegalArgumentException.class, () -> add(book, new Order("two", "USD/JPY", Side.BUY, 10, 1)));
        add(book, new Order("two", "EUR/USD", Side.BUY, 10, 1));
        assertThrows(IllegalArgumentException.class, () -> add(book, new Order("two", "EUR/USD", Side.BUY, 10, 1)));
    }
}
