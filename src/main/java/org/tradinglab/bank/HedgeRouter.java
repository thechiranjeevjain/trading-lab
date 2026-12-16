package org.tradinglab.bank;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.bank.PositionBook.Position;

public final class HedgeRouter {
    private HedgeRouter() {}
    public record Liquidity(String venue, long bid, long ask, long capacity, boolean fresh) {}
    public record Route(String venue, Order order) {}
    public static Optional<Route> route(String hedgeId, Position position, long targetBand, List<Liquidity> venues) {
        throw new UnsupportedOperationException("Day 10");
    }
}
