package com.txlab.exp07_rollback_rules;

import com.txlab.exp01_proxy_basics.AccountOpeningService;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

/** Experiment 07: an exception thrown AFTER the transactional call returned (and committed). */
@Service
public class AfterCommitFailureService {

    private final AccountOpeningService opener;

    public AfterCommitFailureService(AccountOpeningService opener) {
        this.opener = opener;
    }

    /** Not transactional. The transaction belongs to opener.open() only. */
    public void openThenFail(String owner) {
        opener.open(owner, BigDecimal.ZERO);
        throw new IllegalStateException("e.g. sending the welcome e-mail failed");
    }
}
