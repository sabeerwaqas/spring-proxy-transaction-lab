package com.txlab.exp01_proxy_basics;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 01: a Spring bean with one @Transactional method. Otherwise as plain as GreetingService. */
@Service
public class AccountOpeningService {

    private final AccountRepository accounts;

    public AccountOpeningService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public Account open(String owner, BigDecimal initialDeposit) {
        return accounts.save(new Account(owner, initialDeposit));
    }
}
