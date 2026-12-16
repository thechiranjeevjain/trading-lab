package org.tradinglab.connectivity;

import java.util.*;

public final class SessionGate {
    private SessionGate() {}
    public enum Status { ACCEPT, DUPLICATE, GAP, EXPIRED }
    public static final class Session {
        long next = 1;
        final Set<String> accepted = new HashSet<>();
    }
    public static Status receive(Session session,long seq,String actionId,long now,long expires) {
        throw new UnsupportedOperationException("Day 25");
    }
}
