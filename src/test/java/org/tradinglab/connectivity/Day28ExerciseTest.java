package org.tradinglab.connectivity;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.connectivity.MarketStream.*;

@Timeout(10)
class Day28ExerciseTest {
    @Test void boundedStreamCanResynchronizeASlowConsumer() {
        var feed = new Feed(2);
        publish(feed,new Update(1,"105"));
        publish(feed,new Update(2,"106"));
        publish(feed,new Update(3,"110"));
        assertEquals(new Page(Optional.of(new Update(3,"110")),List.of()),poll(feed,0));
        assertEquals(List.of(new Update(2,"106"),new Update(3,"110")),poll(feed,1).changes());
        assertThrows(IllegalArgumentException.class,() -> publish(feed,new Update(5,"111")));
        assertThrows(IllegalArgumentException.class,() -> poll(feed,9));
    }
}
