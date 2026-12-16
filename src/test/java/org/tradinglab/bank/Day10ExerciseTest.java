package org.tradinglab.bank;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.bank.PositionBook.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.bank.HedgeRouter.*;

@Timeout(10)
class Day10ExerciseTest {
    @Test void choosesEligibleLiquidityAndCapsTheHedge() {
        var venues = List.of(new Liquidity("stale",90,91,100,false),new Liquidity("z",100,102,30,true),
                new Liquidity("a",100,102,4,true),new Liquidity("b",101,110,30,true));
        assertEquals(new Route("a",new Order("h","EUR/USD",Side.BUY,102,4)),
                route("h",new Position(-20,0),2,venues).orElseThrow());
        assertEquals(new Route("b",new Order("h","EUR/USD",Side.SELL,101,18)),
                route("h",new Position(20,0),2,venues).orElseThrow());
        assertTrue(route("h",new Position(2,0),2,venues).isEmpty());
    }
}
