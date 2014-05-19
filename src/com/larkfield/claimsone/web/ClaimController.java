package com.larkfield.claimsone.web;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.larkfield.claimsone.claim.Claim;
import com.larkfield.claimsone.claim.ClaimDao;
import com.larkfield.claimsone.recovery.RecoveryPostingService;

/**
 * Claim screens. Replaces ClaimDetailController / ClaimSearchController
 * (SimpleFormController) as part of CLM-1902.
 */
@Controller
public class ClaimController {

    private static final Logger log = Logger.getLogger(ClaimController.class);

    @Autowired
    private ClaimDao claimDao;

    @Autowired
    private RecoveryPostingService recoveryPostingService;

    @RequestMapping("/claim/detail.htm")
    public String detail(@RequestParam("claimId") Long claimId, ModelMap model) {
        Claim claim = claimDao.get(claimId);
        if (claim == null) {
            model.addAttribute("error", "Claim not found: " + claimId);
            return "common/error";
        }
        model.addAttribute("claim", claim);
        model.addAttribute("payments", claimDao.findPayments(claimId));
        model.addAttribute("recoveries", claimDao.findRecoveries(claimId));
        return "claim/claimDetail";
    }

    @RequestMapping(value = "/recovery/post.htm", method = RequestMethod.GET)
    public String recoveryForm(@RequestParam("claimId") Long claimId, ModelMap model) {
        model.addAttribute("claim", claimDao.get(claimId));
        model.addAttribute("recoveryForm", new RecoveryForm(claimId));
        return "recovery/postRecovery";
    }

    @RequestMapping(value = "/recovery/post.htm", method = RequestMethod.POST)
    public String postRecovery(RecoveryForm form, ModelMap model) {
        try {
            Date recoveryDate = new SimpleDateFormat("MM/dd/yyyy").parse(form.getRecoveryDate());
            recoveryPostingService.postRecovery(form.getClaimId(), form.getRecoveryType(),
                    form.getRecoverySource(), new BigDecimal(form.getAmount()), recoveryDate);
        } catch (Exception e) {
            // TODO proper validation messages, for now show what the service said
            log.warn("recovery post failed for claim " + form.getClaimId() + ": " + e.getMessage());
            model.addAttribute("claim", claimDao.get(form.getClaimId()));
            model.addAttribute("error", e.getMessage());
            return "recovery/postRecovery";
        }
        return "redirect:/claim/detail.htm?claimId=" + form.getClaimId();
    }
}
