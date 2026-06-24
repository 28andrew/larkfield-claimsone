package com.larkfield.claimsone.recovery;

import java.math.BigDecimal;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import com.larkfield.claimsone.claim.Claim;
import com.larkfield.claimsone.claim.ClaimDao;

/**
 * Posts subrogation and salvage recoveries against a claim.
 * <p>
 * A recovery reduces net paid on the claim. It is not a payment and never
 * goes on the check register as a check line, Finance nets it at claim level
 * (see CheckRegisterExtract).
 * <p>
 * CLM-4471 (June 2026): vendor subrogation (Brightline Recovery Partners)
 * remits in installments. Each remittance is posted as its own CLAIM_RECOVERY
 * row with RECOVERY_SOURCE = 'vendor_installment' and the same CLAIM_ID, so
 * one claim can now have several recovery rows. Before this there was at most
 * one row per claim per recovery type (UK_CLMREC_CLAIM_TYPE, dropped in
 * V2026_06_24__vendor_subro_installments.sql).
 * <p>
 * NOTE for downstream consumers (extracts, warehouse, reports): sum recoveries
 * per claim BEFORE joining to CLAIM_PAYMENT. Joining CLAIM_RECOVERY to
 * CLAIM_PAYMENT on CLAIM_ID alone repeats every payment once per installment.
 * check_register_extract.sql already does it the right way (CLM-2291).
 *
 * @author rvenkataraman
 */
public class RecoveryPostingService {

    private static final Logger log = Logger.getLogger(RecoveryPostingService.class);

    private ClaimDao claimDao;
    private RecoveryDao recoveryDao;

    public void setClaimDao(ClaimDao claimDao) {
        this.claimDao = claimDao;
    }

    public void setRecoveryDao(RecoveryDao recoveryDao) {
        this.recoveryDao = recoveryDao;
    }

    /**
     * Post an in-house subrogation or a salvage recovery. One per claim per type.
     */
    @Transactional
    public ClaimRecovery postRecovery(Long claimId, String recoveryType, String recoverySource,
                                      BigDecimal amount, Date recoveryDate) {
        Claim claim = loadPostableClaim(claimId);
        checkAmount(amount);
        if (!RecoveryType.isValid(recoveryType)) {
            throw new IllegalArgumentException("Unknown recovery type: " + recoveryType);
        }
        if (!RecoverySource.isValid(recoverySource)) {
            throw new IllegalArgumentException("Unknown recovery source: " + recoverySource);
        }
        if (RecoveryType.SALVAGE.equals(recoveryType) && !RecoverySource.SALVAGE_AUCTION.equals(recoverySource)) {
            // CLM-3018 all salvage goes through the auction yards now
            throw new IllegalArgumentException("Salvage must be posted with source salvage_auction");
        }
        if (RecoverySource.VENDOR_INSTALLMENT.equals(recoverySource)) {
            throw new IllegalArgumentException("Vendor installments are posted by the remittance feed, use postVendorInstallment");
        }
        if (recoveryDao.countByClaimTypeAndSource(claimId, recoveryType, recoverySource) > 0) {
            throw new IllegalStateException(recoveryType + " recovery already posted on claim " + claim.getClaimNumber());
        }

        ClaimRecovery r = new ClaimRecovery();
        r.setClaimId(claimId);
        r.setRecoveryDate(recoveryDate);
        r.setAmount(amount);
        r.setRecoveryType(recoveryType);
        r.setRecoverySource(recoverySource);
        r.setRecoveredAmount(amount);
        recoveryDao.save(r);
        log.info("posted " + recoveryType + " " + amount + " on claim " + claim.getClaimNumber());
        return r;
    }

    /**
     * Post one Brightline remittance. Called once per installment by the
     * remittance feed, so the same claim gets several rows over time.
     * Recovery type is always Subrogation.
     */
    @Transactional
    public ClaimRecovery postVendorInstallment(Long claimId, BigDecimal amount, Date remitDate, String vendorRef) {
        Claim claim = loadPostableClaim(claimId);
        checkAmount(amount);

        ClaimRecovery r = new ClaimRecovery();
        r.setClaimId(claimId);
        r.setRecoveryDate(remitDate);
        r.setAmount(amount);
        r.setRecoveryType(RecoveryType.SUBROGATION);
        r.setRecoverySource(RecoverySource.VENDOR_INSTALLMENT);
        r.setRecoveredAmount(amount);
        recoveryDao.save(r);
        log.info("posted vendor installment " + amount + " (ref " + vendorRef + ") on claim "
                + claim.getClaimNumber() + ", claim total now " + recoveryDao.sumByClaim(claimId));
        return r;
    }

    private Claim loadPostableClaim(Long claimId) {
        Claim claim = claimDao.get(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("No such claim: " + claimId);
        }
        if (claim.isVoid()) {
            throw new IllegalStateException("Cannot post a recovery on void claim " + claim.getClaimNumber());
        }
        return claim;
    }

    private void checkAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Recovery amount must be positive");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Recovery amount has more than 2 decimals: " + amount);
        }
    }
}
