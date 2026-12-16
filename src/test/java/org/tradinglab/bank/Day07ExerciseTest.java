package org.tradinglab.bank;

import org.tradinglab.bank.VenueFeed.Best;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.bank.Pricing.*;

@Timeout(10)
class Day07ExerciseTest {
    @Test void roundsOutwardAndWidensForVolatilityAndSize() {
        assertEquals(new Price(99,104),quote(new Best(100,103),99,0,0));
        assertEquals(new Price(95,108),quote(new Best(100,103),200,2,0));
    }

    @Test void inventorySkewAndMissingPrice() {
        assertEquals(new Price(97,102),quote(new Best(100,103),99,0,200));
        assertEquals(new Price(101,106),quote(new Best(100,103),99,0,-200));
        assertThrows(IllegalArgumentException.class,() -> quote(null,1,0,0));
        assertThrows(ArithmeticException.class,() -> quote(new Best(1,Long.MAX_VALUE),1,0,0));
    }
}
