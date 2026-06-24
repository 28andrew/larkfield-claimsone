package com.larkfield.claimsone.recovery;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.orm.hibernate3.support.HibernateDaoSupport;

/**
 * @author rvenkataraman
 */
public class RecoveryDao extends HibernateDaoSupport {

    public void save(ClaimRecovery recovery) {
        getHibernateTemplate().save(recovery);
    }

    public List findByClaim(Long claimId) {
        return getHibernateTemplate().find(
                "from ClaimRecovery r where r.claimId = ? order by r.recoveryDate, r.recoveryId", claimId);
    }

    public int countByClaimAndType(Long claimId, String recoveryType) {
        List l = getHibernateTemplate().find(
                "select count(*) from ClaimRecovery r where r.claimId = ? and r.recoveryType = ?",
                new Object[] { claimId, recoveryType });
        return ((Number) l.get(0)).intValue();
    }

    public int countByClaimTypeAndSource(Long claimId, String recoveryType, String recoverySource) {
        List l = getHibernateTemplate().find(
                "select count(*) from ClaimRecovery r where r.claimId = ? and r.recoveryType = ? and r.recoverySource = ?",
                new Object[] { claimId, recoveryType, recoverySource });
        return ((Number) l.get(0)).intValue();
    }

    /** Total recovered on the claim, all rows. */
    public BigDecimal sumByClaim(Long claimId) {
        List l = getHibernateTemplate().find(
                "select sum(r.amount) from ClaimRecovery r where r.claimId = ?", claimId);
        Object o = l.isEmpty() ? null : l.get(0);
        return o == null ? BigDecimal.ZERO : (BigDecimal) o;
    }
}
