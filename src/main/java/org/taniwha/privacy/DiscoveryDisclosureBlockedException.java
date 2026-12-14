package org.taniwha.privacy;

@SuppressWarnings("serial")
public final class DiscoveryDisclosureBlockedException extends RuntimeException {
    public DiscoveryDisclosureBlockedException() {
        super(DiscoveryQueryLedger.BLOCKED);
    }
}
