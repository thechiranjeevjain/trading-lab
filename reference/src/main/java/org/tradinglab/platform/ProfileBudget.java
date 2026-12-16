package org.tradinglab.platform;

import java.util.*;

public final class ProfileBudget {
    private ProfileBudget() {}

    public static long totalMib(Set<String> enabled,Map<String,Integer> serviceLimits,long capacityMib) {
        if (capacityMib <= 0) throw new IllegalArgumentException();
        long total = 0;
        for (String service : enabled) {
            var limit = serviceLimits.get(service);
            if (limit == null || limit <= 0) throw new IllegalArgumentException("missing memory limit");
            total += limit;
        }
        if (total > capacityMib) throw new IllegalArgumentException("profiles exceed budget");
        return total;
    }
}
