package com.larkfield.claimsone.recovery;

/**
 * CLAIM_RECOVERY.RECOVERY_TYPE values. Stored as is, mixed case
 * (matches the old mainframe codes, do not "fix").
 *
 * @author rvenkataraman
 */
public final class RecoveryType {

    public static final String SUBROGATION = "Subrogation";
    public static final String SALVAGE = "Salvage";

    private RecoveryType() {
    }

    public static boolean isValid(String type) {
        return SUBROGATION.equals(type) || SALVAGE.equals(type);
    }
}
