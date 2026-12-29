package com.txlab.exp03_transaction_basics;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.LabIntegrationTest;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Experiment 03: inside a @Transactional call. */
class Exp03TransactionBasicsTest extends LabIntegrationTest {

    @Autowired
    DepositService service;

    @Test
    void testThreadHasNoTransaction() {
        assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
    }

    @Test
    void transactionalMethodRunsInATransactionNamedAfterIt() {
        Long id = createAccount("alice", "100.00");

        TxSnapshot inside = service.depositWithTransaction(id, new BigDecimal("50.00"));

        assertThat(inside.active()).isTrue();
        assertThat(inside.name()).isEqualTo(
                "com.txlab.exp03_transaction_basics.DepositService.depositWithTransaction");
        assertThat(inside.readOnly()).isFalse();
    }

    @Test
    void changeToManagedEntityIsSavedAtCommitWithoutCallingSave() {
        Long id = createAccount("alice", "100.00");

        service.depositWithTransaction(id, new BigDecimal("50.00"));

        assertThat(balanceOf(id)).isEqualByComparingTo("150.00"); // dirty checking + flush at commit
    }

    @Test
    void sameCodeWithoutTransactionLosesTheChange() {
        Long id = createAccount("alice", "100.00");

        TxSnapshot inside = service.depositWithoutTransaction(id, new BigDecimal("50.00"));

        assertThat(inside.active()).isFalse();
        assertThat(balanceOf(id)).isEqualByComparingTo("100.00"); // the entity was detached as soon as findById returned
    }

    @Test
    void repositoryMethodStartsItsOwnTransactionWhenNoneExists() {
        TxSnapshot inside = service.openAccountWithoutTransaction("bob");

        assertThat(inside.active()).isFalse();        // the service method itself has none...
        assertThat(accountExists("bob")).isTrue();     // ...but SimpleJpaRepository.save is @Transactional
    }

    @Test
    void callPathGoesThroughProxyAndTransactionInterceptor() {
        List<String> frames = service.callPath();
        frames.forEach(f -> System.out.println("  at " + f));

        assertThat(frames.get(0)).isEqualTo("DepositService.callPath");
        assertThat(frames).contains(
                "TransactionAspectSupport.invokeWithinTransaction",
                "TransactionInterceptor.invoke",
                "CglibAopProxy$DynamicAdvisedInterceptor.intercept");
        assertThat(frames).anyMatch(f -> f.startsWith("DepositService$$SpringCGLIB$$") && f.endsWith(".callPath"));
    }
}
