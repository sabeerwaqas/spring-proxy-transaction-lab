package com.txlab.exp16_async;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.support.TxSnapshot;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 16: transactions are bound to ONE thread. */
class Exp16AsyncTest extends LabIntegrationTest {

    @Autowired
    AsyncCaller caller;

    @Autowired
    AsyncWorker worker;

    @Test
    void transactionDoesNotFollowTheCallToAnotherThread() {
        List<TxSnapshot> s = caller.transactionStateOnEachThread();
        s.forEach(System.out::println);

        assertThat(s.get(0).active()).isTrue();
        assertThat(s.get(1).active()).isFalse();
        assertThat(s.get(1).thread()).startsWith("task-");
        assertThat(s.get(2).active()).isFalse();
    }

    @Test
    void otherThreadCannotSeeUncommittedInsert() {
        long[] counts = caller.countsAfterInsert("alice");

        assertThat(counts[0]).isEqualTo(1);
        assertThat(counts[1]).isZero();
    }

    @Test
    void asyncTransactionalMethodGetsItsOwnTransactionOnItsOwnThread() {
        TxSnapshot s = worker.openAccountAsync("bob").join();

        assertThat(s.active()).isTrue();
        assertThat(s.thread()).startsWith("task-");
        assertThat(s.shortName()).isEqualTo("AsyncWorker.openAccountAsync");
    }

    @Test
    void outerRollbackDoesNotUndoAsyncWork() {
        assertThatThrownBy(() -> caller.asyncWriteThenFail("alice")).isInstanceOf(IllegalStateException.class);

        assertThat(accountExists("alice")).isFalse();
        assertThat(accountExists("alice-async")).isTrue();
    }
}
