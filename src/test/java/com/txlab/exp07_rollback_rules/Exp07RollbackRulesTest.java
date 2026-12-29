package com.txlab.exp07_rollback_rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 07: rollback rules. The exception ALWAYS reaches the caller; the question is only commit vs rollback. */
class Exp07RollbackRulesTest extends LabIntegrationTest {

    @Autowired
    RollbackRulesService service;

    @Autowired
    AfterCommitFailureService afterCommit;

    @Test
    void runtimeException_rollsBack() {
        assertThatThrownBy(() -> service.throwsRuntimeException("a")).isInstanceOf(IllegalStateException.class);
        assertThat(accountExists("a")).isFalse();
    }

    @Test
    void checkedException_commits() {
        assertThatThrownBy(() -> service.throwsCheckedException("a")).isInstanceOf(PaymentDeclinedException.class);
        assertThat(accountExists("a")).isTrue();
    }

    @Test
    void checkedExceptionWithRollbackFor_rollsBack() {
        assertThatThrownBy(() -> service.throwsCheckedExceptionWithRollbackFor("a"))
                .isInstanceOf(PaymentDeclinedException.class);
        assertThat(accountExists("a")).isFalse();
    }

    @Test
    void runtimeExceptionWithNoRollbackFor_commits() {
        assertThatThrownBy(() -> service.throwsRuntimeExceptionWithNoRollbackFor("a"))
                .isInstanceOf(FraudSuspectedException.class);
        assertThat(accountExists("a")).isTrue();
    }

    @Test
    void error_rollsBack() {
        assertThatThrownBy(() -> service.throwsError("a")).isInstanceOf(AssertionError.class);
        assertThat(accountExists("a")).isFalse();
    }

    @Test
    void exceptionAfterTheTransactionCommitted_cannotUndoIt() {
        assertThatThrownBy(() -> afterCommit.openThenFail("a")).isInstanceOf(IllegalStateException.class);
        assertThat(accountExists("a")).isTrue();
    }
}
