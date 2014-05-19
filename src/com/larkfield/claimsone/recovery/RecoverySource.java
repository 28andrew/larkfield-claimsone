package com.larkfield.claimsone.recovery;

/**
 * CLAIM_RECOVERY.RECOVERY_SOURCE values (CLM-3018).
 *
 * @author rvenkataraman
 */
public final class RecoverySource {

    /** Recovered by our own subro unit. One row per claim per type. */
    public static final String IN_HOUSE = "in_house";

    /** Salvage sold at auction (Copart / IAA), net of fees. */
    public static final String SALVAGE_AUCTION = "salvage_auction";

    private RecoverySource() {
    }

    public static boolean isValid(String source) {
        return IN_HOUSE.equals(source)
                || SALVAGE_AUCTION.equals(source);
    }
}
