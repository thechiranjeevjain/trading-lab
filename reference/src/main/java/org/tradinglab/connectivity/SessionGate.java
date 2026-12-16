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
        if (seq <= 0 || actionId == null || actionId.isBlank() || now < 0 || expires < 0) throw new IllegalArgumentException();
        if (seq < session.next) return Status.DUPLICATE;
        if (seq > session.next) return Status.GAP;
        session.next = Math.incrementExact(session.next);
        if (session.accepted.contains(actionId)) return Status.DUPLICATE;
        if (now >= expires) return Status.EXPIRED;
        session.accepted.add(actionId);
        return Status.ACCEPT;
    }
}
