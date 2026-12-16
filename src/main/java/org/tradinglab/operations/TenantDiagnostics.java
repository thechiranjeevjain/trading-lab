package org.tradinglab.operations;

/** A synthetic object-level access check with an already authenticated caller claim. */
public final class TenantDiagnostics {
    public enum Action { READ, RESTART }

    public record Caller(String tenantId, boolean diagnosticsReader) {}

    private TenantDiagnostics() {}

    public static boolean allowed(Caller caller, String resourceTenantId, Action action) {
        throw new UnsupportedOperationException("Senior authorization round");
    }
}
