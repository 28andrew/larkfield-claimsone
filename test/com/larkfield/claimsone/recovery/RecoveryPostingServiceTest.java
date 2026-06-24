package com.larkfield.claimsone.recovery;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.larkfield.claimsone.claim.Claim;
import com.larkfield.claimsone.claim.ClaimDao;

/**
 * Plain stubs, no DB. CLM-3150
 */
public class RecoveryPostingServiceTest {

    private RecoveryPostingService service;
    private StubRecoveryDao recoveryDao;

    @Before
    public void setUp() {
        Claim claim = new Claim();
        claim.setClaimId(new Long(100));
        claim.setClaimNumber("NE-2014-000100");
        claim.setClaimStatus(Claim.STATUS_OPEN);

        recoveryDao = new StubRecoveryDao();
        service = new RecoveryPostingService();
        service.setClaimDao(new StubClaimDao(claim));
        service.setRecoveryDao(recoveryDao);
    }

    @Test
    public void postsInHouseSubrogation() {
        service.postRecovery(new Long(100), RecoveryType.SUBROGATION, RecoverySource.IN_HOUSE,
                new BigDecimal("2500.00"), new Date());
        assertEquals(1, recoveryDao.saved.size());
        assertEquals("in_house", ((ClaimRecovery) recoveryDao.saved.get(0)).getRecoverySource());
    }

    @Test
    public void secondInHouseSubrogationRejected() {
        service.postRecovery(new Long(100), RecoveryType.SUBROGATION, RecoverySource.IN_HOUSE,
                new BigDecimal("2500.00"), new Date());
        try {
            service.postRecovery(new Long(100), RecoveryType.SUBROGATION, RecoverySource.IN_HOUSE,
                    new BigDecimal("100.00"), new Date());
            fail("expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void salvageMustComeFromAuction() {
        service.postRecovery(new Long(100), RecoveryType.SALVAGE, RecoverySource.IN_HOUSE,
                new BigDecimal("900.00"), new Date());
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeAmountRejected() {
        service.postRecovery(new Long(100), RecoveryType.SUBROGATION, RecoverySource.IN_HOUSE,
                new BigDecimal("-1.00"), new Date());
    }

    @Test
    public void vendorInstallmentsStackOnSameClaim() {
        service.postVendorInstallment(new Long(100), new BigDecimal("1200.00"), new Date(), "BRL-88121-1");
        service.postVendorInstallment(new Long(100), new BigDecimal("1200.00"), new Date(), "BRL-88121-2");
        service.postVendorInstallment(new Long(100), new BigDecimal("600.00"), new Date(), "BRL-88121-3");
        assertEquals(3, recoveryDao.saved.size());
        assertEquals(new BigDecimal("3000.00"), recoveryDao.sumByClaim(new Long(100)));
    }

    static class StubClaimDao extends ClaimDao {
        private final Claim claim;
        StubClaimDao(Claim claim) { this.claim = claim; }
        public Claim get(Long claimId) {
            return claim.getClaimId().equals(claimId) ? claim : null;
        }
    }

    static class StubRecoveryDao extends RecoveryDao {
        final List saved = new ArrayList();
        public void save(ClaimRecovery r) { saved.add(r); }
        public int countByClaimAndType(Long claimId, String type) {
            int n = 0;
            for (Iterator it = saved.iterator(); it.hasNext();) {
                ClaimRecovery r = (ClaimRecovery) it.next();
                if (r.getClaimId().equals(claimId) && r.getRecoveryType().equals(type)) n++;
            }
            return n;
        }
        public int countByClaimTypeAndSource(Long claimId, String type, String source) {
            int n = 0;
            for (Iterator it = saved.iterator(); it.hasNext();) {
                ClaimRecovery r = (ClaimRecovery) it.next();
                if (r.getClaimId().equals(claimId) && r.getRecoveryType().equals(type)
                        && r.getRecoverySource().equals(source)) n++;
            }
            return n;
        }
        public BigDecimal sumByClaim(Long claimId) {
            BigDecimal t = BigDecimal.ZERO;
            for (Iterator it = saved.iterator(); it.hasNext();) {
                ClaimRecovery r = (ClaimRecovery) it.next();
                if (r.getClaimId().equals(claimId)) t = t.add(r.getAmount());
            }
            return t;
        }
    }
}
