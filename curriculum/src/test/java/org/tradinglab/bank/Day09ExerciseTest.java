package org.tradinglab.bank;

import java.util.*;
import org.tradinglab.common.Market.Side;
import org.tradinglab.bank.RfqBook.Quote;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.bank.PositionBook.*;

@Timeout(10)
class Day09ExerciseTest {
    @Test void convertsClientSideToBankSideAndMarksThePosition() {
        var ledger = new Ledger();
        var sale = new Quote(1,"a",Side.BUY,10,102,99);
        var purchase = new Quote(2,"b",Side.SELL,4,100,99);
        assertEquals(new Position(-10,1020),book(ledger,sale,10));
        assertEquals(new Position(-6,620),book(ledger,purchase,10));
        assertEquals(new Position(-6,620),book(ledger,sale,10));
        assertEquals(14,marked(new Position(-6,620),101));
    }

    @Test void rejectedOrConflictingTradesDoNotMutate() {
        var ledger = new Ledger();
        assertThrows(IllegalStateException.class,() -> book(ledger,new Quote(1,"a",Side.BUY,11,102,99),10));
        assertEquals(new Position(0,0),ledger.position);
        book(ledger,new Quote(1,"a",Side.BUY,10,102,99),10);
        assertThrows(IllegalArgumentException.class,() -> book(ledger,new Quote(1,"a",Side.SELL,1,1,1),10));
    }
}
