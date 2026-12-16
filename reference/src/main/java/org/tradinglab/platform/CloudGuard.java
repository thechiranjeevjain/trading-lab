package org.tradinglab.platform;

import java.net.URI;
import java.util.*;

public final class CloudGuard {
    private CloudGuard() {}

    public static URI mockEndpoint(String endpoint) {
        var uri = URI.create(endpoint);
        if (!"http".equals(uri.getScheme()) || !"127.0.0.1".equals(uri.getHost()) || uri.getPort() < 1
                || uri.getPort() > 65535 || uri.getUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null || !uri.getRawPath().isEmpty()) throw new IllegalArgumentException("loopback only");
        return uri;
    }

    public static boolean approved(Set<String> planned,Set<String> allowed,boolean explicitApproval) {
        return explicitApproval && !planned.isEmpty() && allowed.containsAll(planned);
    }
}
