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

/**
 * Claim screens. Replaces ClaimDetailController / ClaimSearchController
 * (SimpleFormController) as part of CLM-1902.
 */
@Controller
public class ClaimController {

    private static final Logger log = Logger.getLogger(ClaimController.class);

    @Autowired
    private ClaimDao claimDao;

    @RequestMapping("/claim/detail.htm")
    public String detail(@RequestParam("claimId") Long claimId, ModelMap model) {
        Claim claim = claimDao.get(claimId);
        if (claim == null) {
            model.addAttribute("error", "Claim not found: " + claimId);
            return "common/error";
        }
        model.addAttribute("claim", claim);
        model.addAttribute("payments", claimDao.findPayments(claimId));
        return "claim/claimDetail";
    }
}
