package com.larkfield.claimsone.payment;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * One check / EFT issued on a claim. Maps CLAIMSONE.CLAIM_PAYMENT.
 *
 * @author dkowalczyk
 */
public class ClaimPayment implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String TYPE_INDEMNITY = "indemnity";
    public static final String TYPE_EXPENSE = "expense";

    private Long paymentId;
    private Long claimId;
    private Date paidDate;
    private BigDecimal amount;
    private String paymentType;

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }

    public Date getPaidDate() { return paidDate; }
    public void setPaidDate(Date paidDate) { this.paidDate = paidDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public boolean isIndemnity() {
        return TYPE_INDEMNITY.equals(paymentType);
    }
}
