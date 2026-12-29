package com.txlab.exp14_read_only;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.support.TxSnapshot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessResourceFailureException;

/** Experiment 14: read-only transactions (Hibernate 7 + MariaDB driver). */
class Exp14ReadOnlyTest extends LabIntegrationTest {

    @Autowired
    ReadOnlyService service;

    @Autowired
    ReadOnlyCaller caller;

    @Test
    void dirtyEntityInReadOnlyTransaction_isNotFlushed() {
        Long id = createAccount("alice", "100.00");

        TxSnapshot s = service.depositInReadOnly(id);

        assertThat(s.readOnly()).isTrue();
        assertThat(balanceOf(id)).isEqualByComparingTo("100.00");
    }

    @Test
    void explicitInsertInReadOnlyTransaction_isRejectedByMariaDb() {
        // Spring sets the JDBC connection read-only; the MariaDB driver turns that into a READ ONLY transaction.
        assertThatThrownBy(() -> service.insertInReadOnly("alice"))
                .isInstanceOf(DataAccessResourceFailureException.class)
                .hasMessageContaining("Cannot execute statement in a READ ONLY transaction");
        assertThat(accountExists("alice")).isFalse();
    }

    @Test
    void readOnlyInnerJoiningReadWriteOuter_readOnlyIsIgnored() {
        Long id = createAccount("alice", "100.00");

        TxSnapshot inner = caller.readWriteOuterCallsReadOnlyInner(id);

        assertThat(inner.readOnly()).isFalse(); // the outer transaction's flag wins
        assertThat(balanceOf(id)).isEqualByComparingTo("150.00");
    }

    @Test
    void readWriteInnerJoiningReadOnlyOuter_changeIsLost() {
        Long id = createAccount("alice", "100.00");

        TxSnapshot inner = caller.readOnlyOuterCallsReadWriteInner(id);

        assertThat(inner.readOnly()).isTrue();
        assertThat(balanceOf(id)).isEqualByComparingTo("100.00");
    }
}
