package org.tradinglab.bank;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.bank.PositionBook.Position;

public final class HedgeRouter {
    private HedgeRouter() {}
    public record Liquidity(String venue, long bid, long ask, long capacity, boolean fresh) {}
    public record Route(String venue, Order order) {}
    public static Optional<Route> route(String hedgeId, Position position, long targetBand, List<Liquidity> venues) {
        if (targetBand < 0) throw new IllegalArgumentException();
        long magnitude = Math.absExact(position.baseUnits());
        if (magnitude <= targetBand) return Optional.empty();
        boolean buy = position.baseUnits() < 0;
        Comparator<Liquidity> price = buy ? Comparator.comparingLong(Liquidity::ask)
                : Comparator.comparingLong(Liquidity::bid).reversed();
        return venues.stream().filter(v -> v.fresh() && v.capacity() > 0 && v.bid() > 0 && v.ask() >= v.bid())
                .min(price.thenComparing(Liquidity::venue))
                .map(v -> new Route(v.venue(), new Order(hedgeId,"EUR/USD",buy ? Side.BUY : Side.SELL,
                        buy ? v.ask() : v.bid(),Math.min(v.capacity(),magnitude - targetBand))));
    }
}
