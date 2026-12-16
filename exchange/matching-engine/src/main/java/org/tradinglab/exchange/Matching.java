package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.exchange.PriceLevels.Book;

public final class Matching {
    private Matching() {}

    public static List<Trade> submit(Book book, Order incoming) {
        throw new UnsupportedOperationException("Day 03");
    }
}
