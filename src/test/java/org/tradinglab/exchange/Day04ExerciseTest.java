package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.exchange.PriceLevels.Book;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.exchange.OrderLifecycle.*;

@Timeout(10)
class Day04ExerciseTest {
    @Test void partialCancelPreservesPriorityAndFullCancelKeepsIdReserved() {
        var session = new Session();
        submit(session, new Order("a","EUR/USD",Side.SELL,100,4));
        submit(session, new Order("b","EUR/USD",Side.SELL,100,4));
        assertEquals(2, cancel(session,"a",2));
        var fills = submit(session, new Order("c","EUR/USD",Side.BUY,100,3));
        assertEquals(List.of(2L,1L), fills.stream().map(Trade::units).toList());
        assertEquals("a", fills.getFirst().maker());
        assertEquals(0, cancel(session,"a",1));
        assertEquals(3, cancel(session,"b",10));
        assertThrows(IllegalArgumentException.class, () -> submit(session,new Order("b","EUR/USD",Side.SELL,101,4)));
        assertThrows(IllegalArgumentException.class, () -> cancel(session,"x",0));
    }

    @Test void replaySeedAndConserveQuantity() {
        var first = seeded(41,50);
        assertEquals(first, seeded(41,50));
        assertNotEquals(first, seeded(43,50));
        var session = new Session();
        long traded = first.stream().flatMap(o -> submit(session,o).stream()).mapToLong(Trade::units).sum();
        long rested = List.of(session.book.bids, session.book.asks).stream().flatMap(m -> m.values().stream())
                .flatMap(Collection::stream).mapToLong(Order::units).sum();
        assertEquals(first.stream().mapToLong(Order::units).sum(), rested + 2 * traded);
    }
}
