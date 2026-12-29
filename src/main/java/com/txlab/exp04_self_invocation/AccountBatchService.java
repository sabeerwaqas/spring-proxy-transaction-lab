package com.txlab.exp04_self_invocation;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Experiment 04: self-invocation. A call to `this.method()` never leaves the target object, so the proxy
 * (and its TransactionInterceptor) never sees it. The annotation on the called method is simply not read.
 */
@Service
public class AccountBatchService {

    private final AccountRepository accounts;
    private final AccountWriter writer;
    private final TransactionTemplate transactionTemplate;
    private final AccountBatchService self;

    /**
     * {@code @Lazy self}: Spring injects a small lazy-resolution proxy that looks up the real bean (the
     * transactional proxy) on first use. Without @Lazy this would be a circular dependency.
     */
    public AccountBatchService(AccountRepository accounts, AccountWriter writer,
            TransactionTemplate transactionTemplate, @Lazy AccountBatchService self) {
        this.accounts = accounts;
        this.writer = writer;
        this.transactionTemplate = transactionTemplate;
        this.self = self;
    }

    // ---- the method everybody calls ----

    /** Opens an account, then fails. Should leave NO account behind if a transaction is applied. */
    @Transactional
    public void openThenFail(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        throw new IllegalStateException("failure after saving " + owner);
    }

    @Transactional
    public TxSnapshot transactionalProbe() {
        return TxSnapshot.capture();
    }

    // ---- the bug ----

    /** Not transactional; calls the transactional method on `this`. */
    public void openThenFailViaThis(String owner) {
        this.openThenFail(owner);
    }

    public TxSnapshot probeViaThis() {
        return this.transactionalProbe();
    }

    // ---- the bug in reverse: an inner REQUIRES_NEW that is silently ignored ----

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TxSnapshot requiresNewProbe() {
        return TxSnapshot.capture();
    }

    @Transactional
    public List<TxSnapshot> outerCallsRequiresNewViaThis() {
        return List.of(TxSnapshot.capture(), this.requiresNewProbe());
    }

    @Transactional
    public List<TxSnapshot> outerCallsRequiresNewViaSelf() {
        return List.of(TxSnapshot.capture(), self.requiresNewProbe());
    }

    // ---- three fixes ----

    /** Fix 1 (preferred): move the transactional method to another bean. */
    public void openThenFailViaOtherBean(String owner) {
        writer.openThenFail(owner);
    }

    /** Fix 2: call through a reference to our own proxy. Works, but hides a design smell. */
    public void openThenFailViaSelfReference(String owner) {
        self.openThenFail(owner);
    }

    /** Fix 3: programmatic transaction. No proxy involved at all. */
    public void openThenFailViaTransactionTemplate(String owner) {
        transactionTemplate.executeWithoutResult(status -> {
            accounts.save(new Account(owner, BigDecimal.ZERO));
            throw new IllegalStateException("failure after saving " + owner);
        });
    }
}
