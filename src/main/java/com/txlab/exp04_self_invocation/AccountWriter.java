package com.txlab.exp04_self_invocation;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 04, fix 1: the transactional work lives in a separate bean, so callers always go through its proxy. */
@Service
public class AccountWriter {

    private final AccountRepository accounts;

    public AccountWriter(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public void openThenFail(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        throw new IllegalStateException("failure after saving " + owner);
    }
}
