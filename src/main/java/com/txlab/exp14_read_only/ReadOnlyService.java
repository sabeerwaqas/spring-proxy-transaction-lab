package com.txlab.exp14_read_only;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 14: what does readOnly = true actually do? */
@Service
public class ReadOnlyService {

    private final AccountRepository accounts;

    public ReadOnlyService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    /** Modifies a managed entity inside a read-only transaction. */
    @Transactional(readOnly = true)
    public TxSnapshot depositInReadOnly(Long id) {
        accounts.findById(id).orElseThrow().deposit(new BigDecimal("50.00"));
        return TxSnapshot.capture();
    }

    /** An explicit INSERT inside a read-only transaction. */
    @Transactional(readOnly = true)
    public void insertInReadOnly(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
    }

    /** Read-write, used as an inner call from a read-only outer method. */
    @Transactional
    public TxSnapshot depositReadWrite(Long id) {
        accounts.findById(id).orElseThrow().deposit(new BigDecimal("50.00"));
        return TxSnapshot.capture();
    }
}
