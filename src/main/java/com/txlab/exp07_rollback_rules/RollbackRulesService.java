package com.txlab.exp07_rollback_rules;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 07: every method saves an account, then throws. Which saves survive?
 * Default rule: roll back on RuntimeException and Error; COMMIT on checked exceptions.
 */
@Service
public class RollbackRulesService {

    private final AccountRepository accounts;

    public RollbackRulesService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public void throwsRuntimeException(String owner) {
        save(owner);
        throw new IllegalStateException("unchecked");
    }

    @Transactional
    public void throwsCheckedException(String owner) throws PaymentDeclinedException {
        save(owner);
        throw new PaymentDeclinedException("card declined");
    }

    @Transactional(rollbackFor = PaymentDeclinedException.class)
    public void throwsCheckedExceptionWithRollbackFor(String owner) throws PaymentDeclinedException {
        save(owner);
        throw new PaymentDeclinedException("card declined");
    }

    @Transactional(noRollbackFor = FraudSuspectedException.class)
    public void throwsRuntimeExceptionWithNoRollbackFor(String owner) {
        save(owner);
        throw new FraudSuspectedException("flagged for review, but keep the record");
    }

    @Transactional
    public void throwsError(String owner) {
        save(owner);
        throw new AssertionError("an Error, not an Exception");
    }

    private void save(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
    }
}
