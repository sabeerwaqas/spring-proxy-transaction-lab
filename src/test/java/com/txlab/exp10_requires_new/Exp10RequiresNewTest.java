package com.txlab.exp10_requires_new;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.support.TxSnapshot;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 10: REQUIRES_NEW. */
class Exp10RequiresNewTest extends LabIntegrationTest {

    @Autowired
    OrderPlacementService service;

    @Test
    void innerRunsInItsOwnTransaction_outerIsResumedAfterwards() {
        List<TxSnapshot> s = service.placeOrder("SKU-1", 2);

        assertThat(s.get(0).shortName()).isEqualTo("OrderPlacementService.placeOrder");
        assertThat(s.get(1).shortName()).isEqualTo("AuditService.record");
        assertThat(s.get(2).shortName()).isEqualTo("OrderPlacementService.placeOrder");
    }

    @Test
    void outerRollsBack_innerAlreadyCommitted() {
        assertThatThrownBy(() -> service.placeOrderThenFail("SKU-1", 2)).isInstanceOf(IllegalStateException.class);

        assertThat(count("purchase_order")).isZero();
        assertThat(count("audit_log")).isEqualTo(1);
    }

    @Test
    void innerTransactionCannotSeeOuterUncommittedRows() {
        long[] counts = service.orderCountsFromBothTransactions("SKU-1");

        assertThat(counts[0]).isEqualTo(1); // the outer transaction sees its own insert
        assertThat(counts[1]).isZero();     // the new transaction (other connection) does not
    }
}
