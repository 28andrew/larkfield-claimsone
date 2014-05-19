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
        if (recoveryDao.countByClaimAndType(claimId, recoveryType) > 0) {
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
