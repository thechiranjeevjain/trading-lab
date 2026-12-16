package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.exchange.ReservationLedger.*;

@Timeout(10)
class Day05ExerciseTest {
    @Test void reservesAtLimitAndReleasesPriceImprovement() {
        var ledger = new Ledger();
        register(ledger,"A",1000,1);
        register(ledger,"B",0,3);
        assertTrue(reserve(ledger,"A",new Order("a","EUR/USD",Side.BUY,100,10)));
        assertFalse(reserve(ledger,"A",new Order("x","EUR/USD",Side.BUY,10,1)));
        assertTrue(reserve(ledger,"B",new Order("b","EUR/USD",Side.SELL,80,3)));
        fill(ledger,"a",90,3);
        fill(ledger,"b",90,3);
        assertEquals(new Account(730,4),balance(ledger,"A"));
        assertEquals(new Account(270,0),balance(ledger,"B"));
        assertTrue(reserve(ledger,"A",new Order("x","EUR/USD",Side.BUY,30,1)));
        release(ledger,"a");
        assertTrue(reserve(ledger,"A",new Order("y","EUR/USD",Side.BUY,700,1)));
    }

    @Test void invalidFillLeavesBalancesIntact() {
        var ledger = new Ledger();
        register(ledger,"A",100,0);
        assertTrue(reserve(ledger,"A",new Order("a","EUR/USD",Side.BUY,100,1)));
        assertThrows(IllegalArgumentException.class, () -> fill(ledger,"a",101,1));
        assertEquals(new Account(100,0),balance(ledger,"A"));
    }
}
