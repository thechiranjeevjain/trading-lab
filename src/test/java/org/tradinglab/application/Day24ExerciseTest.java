package org.tradinglab.application;

import java.util.*;
import java.util.function.Function;
import org.tradinglab.common.Market.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.application.OrderEndpoint.*;

@Timeout(10)
class Day24ExerciseTest {
    @Test void invalidDuplicateAndConflictingRequests() {
        var boundary = new Boundary();
        var order = new Order("x","EUR/USD",org.tradinglab.common.Market.Side.BUY,100,2);
        assertEquals(400,submit(boundary,"k",null,o -> fail()).status());
        var first = submit(boundary,"k",order,Order::id);
        assertEquals(new Reply(202,"x"),first);
        assertEquals(first,submit(boundary,"k",order,o -> fail()));
        var changed = new Order("x","EUR/USD",order.side(),100,3);
        assertEquals(409,submit(boundary,"k",changed,o -> fail()).status());
    }
}
