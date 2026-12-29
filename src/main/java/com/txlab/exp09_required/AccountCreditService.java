package com.txlab.exp09_required;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 09: puts money in. */
@Service
public class AccountCreditService {

    private final AccountRepository accounts;

    public AccountCreditService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public TxSnapshot credit(Long accountId, BigDecimal amount) {
        Account account = accounts.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("No account " + accountId));
        account.deposit(amount);
        return TxSnapshot.capture();
    }
}
