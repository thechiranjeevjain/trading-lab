package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.exchange.PriceLevels.Book;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.exchange.Matching.*;

@Timeout(10)
class Day03ExerciseTest {
    @Test void fillsInFifoAtRestingPriceAndKeepsPartialMaker() {
        var book = new Book();
        submit(book, new Order("a", "EUR/USD", Side.SELL, 100, 3));
        submit(book, new Order("b", "EUR/USD", Side.SELL, 100, 3));
        var trades = submit(book, new Order("c", "EUR/USD", Side.BUY, 110, 4));
        assertEquals(List.of(new Trade(1,"a","c",100,3), new Trade(2,"b","c",100,1)), trades);
        assertEquals(2, PriceLevels.at(book, Side.SELL, 100).getFirst().units());
    }

    @Test void nonCrossingAndIncomingRemainderRest() {
        var book = new Book();
        submit(book,new Order("bid", "EUR/USD", Side.BUY, 90, 2));
        assertTrue(submit(book,new Order("ask", "EUR/USD", Side.SELL, 95, 1)).isEmpty());
        assertEquals(2, submit(book,new Order("cross", "EUR/USD", Side.SELL, 90, 3)).getFirst().units());
        assertTrue(PriceLevels.best(book, Side.BUY).isEmpty());
        assertEquals(1, PriceLevels.at(book,Side.SELL,90).getFirst().units());
    }
}
