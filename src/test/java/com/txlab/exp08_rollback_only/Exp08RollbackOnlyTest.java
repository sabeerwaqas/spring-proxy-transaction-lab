package com.txlab.exp08_rollback_only;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.UnexpectedRollbackException;

/** Experiment 08: swallowed exceptions and rollback-only. */
class Exp08RollbackOnlyTest extends LabIntegrationTest {

    @Autowired
    RollbackOnlyService service;

    @Test
    void catchingYourOwnException_commits() {
        service.catchOwnException("a");
        assertThat(accountExists("a")).isTrue();
    }

    @Test
    void catchingExceptionFromJoinedTransactionalBean_unexpectedRollback() {
        assertThatThrownBy(() -> service.catchExceptionFromTransactionalBean("a"))
                .isInstanceOf(UnexpectedRollbackException.class)
                .hasMessageContaining("rollback-only");
        assertThat(accountExists("a")).isFalse();
    }

    @Test
    void catchingExceptionFromNonTransactionalBean_commits() {
        service.catchExceptionFromPlainMethod("a");
        assertThat(accountExists("a")).isTrue();
    }

    @Test
    void catchingExceptionFromRequiresNew_outerCommits_innerRolledBack() {
        service.catchExceptionFromRequiresNew("a");
        assertThat(accountExists("a")).isTrue();
        assertThat(accountExists("a-inner")).isFalse();
    }

    @Test
    void setRollbackOnlyInTheMethodThatStartedTheTransaction_silentRollback() {
        assertThatCode(() -> service.markRollbackOnlyAndReturn("a")).doesNotThrowAnyException();
        assertThat(accountExists("a")).isFalse();
    }

    @Test
    void catchingDuplicateKeyFromRepository_unexpectedRollback() {
        assertThatThrownBy(() -> service.catchDuplicateKey("a", "PAY-1"))
                .isInstanceOf(UnexpectedRollbackException.class);
        assertThat(accountExists("a")).isFalse();
        assertThat(count("payment")).isZero();
    }
}
