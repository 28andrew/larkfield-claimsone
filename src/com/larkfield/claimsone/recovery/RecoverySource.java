package com.larkfield.claimsone.recovery;

/**
 * CLAIM_RECOVERY.RECOVERY_SOURCE values (CLM-3018).
 *
 * @author rvenkataraman
 */
public final class RecoverySource {

    /** Recovered by our own subro unit. One row per claim per type. */
    public static final String IN_HOUSE = "in_house";

    /**
     * Vendor subrogation (Brightline), posted per remittance. A claim can have
     * MANY rows with this source. CLM-4471, first postings July 2026.
     */
    public static final String VENDOR_INSTALLMENT = "vendor_installment";

    /** Salvage sold at auction (Copart / IAA), net of fees. */
    public static final String SALVAGE_AUCTION = "salvage_auction";

    private RecoverySource() {
    }

    public static boolean isValid(String source) {
        return IN_HOUSE.equals(source)
                || VENDOR_INSTALLMENT.equals(source)
                || SALVAGE_AUCTION.equals(source);
    }
}
