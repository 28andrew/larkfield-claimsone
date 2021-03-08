package com.larkfield.claimsone.claim;

import java.io.Serializable;
import java.util.Date;

/**
 * Claim header. Maps CLAIMSONE.CLAIM, see Claim.hbm.xml
 *
 * @author dkowalczyk
 */
public class Claim implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_REOPENED = "REOPENED";
    public static final String STATUS_VOID = "VOID";

    private Long claimId;
    private String claimNumber;
    private Long policyId;
    private String regionCode;
    private String lineOfBusiness;
    private Date lossDate;
    private Date reportedDate;
    private String causeOfLoss;
    private String claimStatus;
    private Date closedDate;
    private Date createdAt;
    private Date updatedAt;

    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }

    public String getClaimNumber() { return claimNumber; }
    public void setClaimNumber(String claimNumber) { this.claimNumber = claimNumber; }

    public Long getPolicyId() { return policyId; }
    public void setPolicyId(Long policyId) { this.policyId = policyId; }

    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }

    public String getLineOfBusiness() { return lineOfBusiness; }
    public void setLineOfBusiness(String lineOfBusiness) { this.lineOfBusiness = lineOfBusiness; }

    public Date getLossDate() { return lossDate; }
    public void setLossDate(Date lossDate) { this.lossDate = lossDate; }

    public Date getReportedDate() { return reportedDate; }
    public void setReportedDate(Date reportedDate) { this.reportedDate = reportedDate; }

    public String getCauseOfLoss() { return causeOfLoss; }
    public void setCauseOfLoss(String causeOfLoss) { this.causeOfLoss = causeOfLoss; }

    public String getClaimStatus() { return claimStatus; }
    public void setClaimStatus(String claimStatus) { this.claimStatus = claimStatus; }

    public Date getClosedDate() { return closedDate; }
    public void setClosedDate(Date closedDate) { this.closedDate = closedDate; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public boolean isVoid() {
        return STATUS_VOID.equals(claimStatus);
    }

    public String toString() {
        return "Claim[" + claimId + "," + claimNumber + "," + claimStatus + "]";
    }
}
