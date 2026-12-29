package com.txlab.exp08_rollback_only;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.domain.Payment;
import com.txlab.domain.PaymentRepository;

import java.math.BigDecimal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/** Experiment 08: catching exceptions inside transactions, and the rollback-only flag. */
@Service
public class RollbackOnlyService {

    private final AccountRepository accounts;
    private final PaymentRepository payments;
    private final RiskyStep risky;

    public RollbackOnlyService(AccountRepository accounts, PaymentRepository payments, RiskyStep risky) {
        this.accounts = accounts;
        this.payments = payments;
        this.risky = risky;
    }

    /** The exception never reaches any interceptor. */
    @Transactional
    public void catchOwnException(String owner) {
        save(owner);
        try {
            throw new IllegalStateException("handled locally");
        } catch (IllegalStateException ignored) {
            // swallowed
        }
    }

    /** The famous one. */
    @Transactional
    public void catchExceptionFromTransactionalBean(String owner) {
        save(owner);
        try {
            risky.failInsideCallersTransaction();
        } catch (IllegalStateException ignored) {
            // "it's optional, carry on"
        }
    }

    @Transactional
    public void catchExceptionFromPlainMethod(String owner) {
        save(owner);
        try {
            risky.failWithoutTransactionalAnnotation();
        } catch (IllegalStateException ignored) {
        }
    }

    @Transactional
    public void catchExceptionFromRequiresNew(String owner) {
        save(owner);
        try {
            risky.saveThenFailInOwnTransaction(owner + "-inner");
        } catch (IllegalStateException ignored) {
        }
    }

    /** Returns normally, yet nothing is committed. */
    @Transactional
    public void markRollbackOnlyAndReturn(String owner) {
        save(owner);
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
    }

    /** Realistic: "insert, and if the reference already exists just ignore it". */
    @Transactional
    public void catchDuplicateKey(String owner, String reference) {
        Account account = save(owner);
        payments.save(new Payment(reference, account, BigDecimal.TEN, "NEW"));
        try {
            payments.save(new Payment(reference, account, BigDecimal.TEN, "NEW")); // same reference: UNIQUE violation
        } catch (DataIntegrityViolationException ignored) {
            // "duplicate, fine"
        }
    }

    private Account save(String owner) {
        return accounts.save(new Account(owner, BigDecimal.ZERO));
    }
}
