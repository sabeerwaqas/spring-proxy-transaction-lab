package com.txlab.exp03_transaction_basics;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.support.CallStack;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 03: what @Transactional changes for the SAME code.
 * Note that neither deposit method calls save(): watch what reaches the database.
 */
@Service
public class DepositService {

    private final AccountRepository accounts;

    public DepositService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public TxSnapshot depositWithTransaction(Long accountId, BigDecimal amount) {
        Account account = accounts.findById(accountId).orElseThrow();
        account.deposit(amount);
        return TxSnapshot.capture();
    }

    public TxSnapshot depositWithoutTransaction(Long accountId, BigDecimal amount) {
        Account account = accounts.findById(accountId).orElseThrow();
        account.deposit(amount);
        return TxSnapshot.capture();
    }

    /** No @Transactional here, but the repository has its own. */
    public TxSnapshot openAccountWithoutTransaction(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        return TxSnapshot.capture();
    }

    @Transactional
    public List<String> callPath() {
        return CallStack.interestingFrames();
    }
}
