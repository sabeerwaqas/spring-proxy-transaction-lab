package com.txlab.exp18_isolation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/** Experiment 18: isolation levels and concurrent updates on MariaDB/InnoDB (default: REPEATABLE READ). */
class Exp18IsolationTest extends LabIntegrationTest {

    @Autowired
    ConcurrencyLab lab;

    @Test
    void mariaDbDefaultIsolationIsRepeatableRead() {
        assertThat(jdbc.queryForObject("SELECT @@transaction_isolation", String.class)).isEqualTo("REPEATABLE-READ");
    }

    @Test
    void repeatableRead_secondReadIgnoresTheOtherCommit() {
        Long id = createAccount("alice", "100.00");

        BigDecimal[] reads = lab.readTwiceWhileOtherTransactionCommits(id, ConcurrencyLab.REPEATABLE_READ);

        assertThat(reads[0]).isEqualByComparingTo("100.00");
        assertThat(reads[1]).isEqualByComparingTo("100.00"); // same snapshot for the whole transaction
        assertThat(balanceOf(id)).isEqualByComparingTo("150.00");
    }

    @Test
    void readCommitted_secondReadSeesTheOtherCommit() {
        Long id = createAccount("alice", "100.00");

        BigDecimal[] reads = lab.readTwiceWhileOtherTransactionCommits(id, ConcurrencyLab.READ_COMMITTED);

        assertThat(reads[0]).isEqualByComparingTo("100.00");
        assertThat(reads[1]).isEqualByComparingTo("150.00"); // non-repeatable read
    }

    @Test
    void readModifyWriteWithoutLocking_losesAnUpdate() {
        Long id = createAccount("alice", "100.00");

        lab.lostUpdate(id);

        assertThat(balanceOf(id)).isEqualByComparingTo("110.00"); // two deposits of 10, one is lost
    }

    @Test
    void pessimisticLock_secondTransactionWaits_noUpdateLost() throws Exception {
        Long id = createAccount("alice", "100.00");

        boolean bWasBlocked = lab.pessimisticLock(id);

        assertThat(bWasBlocked).isTrue();
        assertThat(balanceOf(id)).isEqualByComparingTo("120.00");
    }

    @Test
    void optimisticLock_secondWriterFails_insteadOfOverwriting() {
        jdbc.update("INSERT INTO inventory_item (sku, stock, version) VALUES ('SKU-1', 10, 0)");

        assertThatThrownBy(() -> lab.optimisticLock("SKU-1"))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        assertThat(jdbc.queryForObject("SELECT stock FROM inventory_item WHERE sku = 'SKU-1'", Integer.class))
                .isEqualTo(9); // only B's reservation committed
    }
}
