package com.larkfield.claimsone.claim;

import java.util.List;

import org.springframework.orm.hibernate3.support.HibernateDaoSupport;

/**
 * @author dkowalczyk
 */
public class ClaimDao extends HibernateDaoSupport {

    public Claim get(Long claimId) {
        return (Claim) getHibernateTemplate().get(Claim.class, claimId);
    }

    public Claim findByNumber(String claimNumber) {
        List list = getHibernateTemplate().find(
                "from Claim c where c.claimNumber = ?", claimNumber);
        return list.isEmpty() ? null : (Claim) list.get(0);
    }

    public List findPayments(Long claimId) {
        return getHibernateTemplate().find(
                "from ClaimPayment p where p.claimId = ? order by p.paidDate", claimId);
    }

    public List findRecoveries(Long claimId) {
        return getHibernateTemplate().find(
                "from ClaimRecovery r where r.claimId = ? order by r.recoveryDate, r.recoveryId", claimId);
    }

    public void save(Claim claim) {
        getHibernateTemplate().saveOrUpdate(claim);
    }
}
