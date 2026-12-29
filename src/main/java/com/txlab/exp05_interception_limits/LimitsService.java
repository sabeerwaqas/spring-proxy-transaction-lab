package com.txlab.exp05_interception_limits;

import com.txlab.domain.AccountRepository;
import com.txlab.support.TxSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 05: @Transactional on every kind of method. Which ones does the CGLIB proxy actually intercept?
 * (The tests sit in the same package so they can call protected and package-private methods.)
 */
@Service
public class LimitsService {

    private final AccountRepository accounts;

    public LimitsService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public TxSnapshot publicMethod() {
        return TxSnapshot.capture();
    }

    @Transactional
    protected TxSnapshot protectedMethod() {
        return TxSnapshot.capture();
    }

    @Transactional
    TxSnapshot packagePrivateMethod() {
        return TxSnapshot.capture();
    }

    /** final: a subclass cannot override it, so the CGLIB proxy cannot intercept it. */
    @Transactional
    public final TxSnapshot finalMethod() {
        return TxSnapshot.capture();
    }

    /** final AND uses an injected field. Look at what happens when it runs on the proxy instance. */
    @Transactional
    public final long finalMethodUsingAField() {
        return accounts.count();
    }

    /** static: belongs to the class, not to any object, so no proxy can stand in front of it. */
    @Transactional
    public static TxSnapshot staticMethod() {
        return TxSnapshot.capture();
    }

    /** private: only callable from inside this class, i.e. always self-invocation. */
    @Transactional
    private TxSnapshot privateMethod() {
        return TxSnapshot.capture();
    }

    public TxSnapshot callsPrivateMethod() {
        return privateMethod();
    }
}
