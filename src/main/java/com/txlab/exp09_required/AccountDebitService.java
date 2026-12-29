package com.txlab.exp09_required;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 09: takes money out. REQUIRED (the default): join a transaction if there is one, else start one. */
@Service
public class AccountDebitService {

    private final AccountRepository accounts;

    public AccountDebitService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public TxSnapshot debit(Long accountId, BigDecimal amount) {
        Account account = accounts.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("No account " + accountId));
        account.withdraw(amount);
        return TxSnapshot.capture();
    }
}
