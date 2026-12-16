package org.tradinglab.bank;

import java.util.*;
import org.tradinglab.common.Market.Side;
import org.tradinglab.bank.Pricing.Price;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.bank.RfqBook.*;

@Timeout(10)
class Day08ExerciseTest {
    @Test void onlyTheRightClientCanConsumeOnceAndExpiryIsExclusive() {
        var desk = new Desk();
        var q = issue(desk,"A",Side.BUY,10,new Price(100,102),1000,20);
        assertEquals(102,q.ticks());
        assertTrue(accept(desk,q.id(),"B",1010).isEmpty());
        assertEquals(q,accept(desk,q.id(),"A",1019).orElseThrow());
        assertTrue(accept(desk,q.id(),"A",1019).isEmpty());
        var expired = issue(desk,"A",Side.SELL,10,new Price(100,102),1000,20);
        assertEquals(100,expired.ticks());
        assertTrue(accept(desk,expired.id(),"A",1020).isEmpty());
    }

    @Test void expiredQuotesReclaimBoundedAdmissionCapacity() {
        var desk = new Desk();
        var price = new Price(100,102);
        for (int i=0;i<256;i++) issue(desk,"a",Side.SELL,1,price,100,3);
        assertThrows(IllegalStateException.class,() -> issue(desk,"a",Side.SELL,1,price,102,3));
        assertEquals(257,issue(desk,"a",Side.SELL,1,price,103,3).id());
    }
}
