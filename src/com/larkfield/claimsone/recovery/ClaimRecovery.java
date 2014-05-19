package com.larkfield.claimsone.recovery;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Subrogation or salvage recovery on a claim. Maps CLAIMSONE.CLAIM_RECOVERY.
 *
 * @author rvenkataraman
 */
public class ClaimRecovery implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long recoveryId;
    private Long claimId;
    private Date recoveryDate;
    private BigDecimal amount;
    private String recoveryType;
    private String recoverySource;
    private BigDecimal recoveredAmount;

    public Long getRecoveryId() { return recoveryId; }
    public void setRecoveryId(Long recoveryId) { this.recoveryId = recoveryId; }

    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }

    public Date getRecoveryDate() { return recoveryDate; }
    public void setRecoveryDate(Date recoveryDate) { this.recoveryDate = recoveryDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getRecoveryType() { return recoveryType; }
    public void setRecoveryType(String recoveryType) { this.recoveryType = recoveryType; }

    public String getRecoverySource() { return recoverySource; }
    public void setRecoverySource(String recoverySource) { this.recoverySource = recoverySource; }

    public BigDecimal getRecoveredAmount() { return recoveredAmount; }
    public void setRecoveredAmount(BigDecimal recoveredAmount) { this.recoveredAmount = recoveredAmount; }
}
