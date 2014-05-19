package com.larkfield.claimsone.web;

/**
 * Backing object for recovery/postRecovery.jsp
 */
public class RecoveryForm {

    private Long claimId;
    private String recoveryType;
    private String recoverySource;
    private String recoveryDate;
    private String amount;

    public RecoveryForm() {
    }

    public RecoveryForm(Long claimId) {
        this.claimId = claimId;
    }

    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }

    public String getRecoveryType() { return recoveryType; }
    public void setRecoveryType(String recoveryType) { this.recoveryType = recoveryType; }

    public String getRecoverySource() { return recoverySource; }
    public void setRecoverySource(String recoverySource) { this.recoverySource = recoverySource; }

    public String getRecoveryDate() { return recoveryDate; }
    public void setRecoveryDate(String recoveryDate) { this.recoveryDate = recoveryDate; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
}
