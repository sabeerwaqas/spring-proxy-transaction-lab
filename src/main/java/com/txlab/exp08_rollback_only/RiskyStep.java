package com.txlab.exp08_rollback_only;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 08: a step that fails, in three flavours. Only the annotations differ. */
@Service
public class RiskyStep {

    private final AccountRepository accounts;

    public RiskyStep(AccountRepository accounts) {
        this.accounts = accounts;
    }

    /** Joins the caller's transaction. When it throws, its interceptor marks the SHARED transaction rollback-only. */
    @Transactional
    public void failInsideCallersTransaction() {
        throw new IllegalStateException("inner step failed");
    }

    /** No interceptor at all: the exception is just a Java exception passing through. */
    public void failWithoutTransactionalAnnotation() {
        throw new IllegalStateException("inner step failed");
    }

    /** Own transaction: its rollback cannot touch the caller's transaction. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveThenFailInOwnTransaction(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        throw new IllegalStateException("inner step failed");
    }
}
