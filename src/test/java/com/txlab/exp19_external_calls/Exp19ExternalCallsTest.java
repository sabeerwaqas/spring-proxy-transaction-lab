package com.txlab.exp19_external_calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 19: a database rollback cannot undo a call to another system. */
class Exp19ExternalCallsTest extends LabIntegrationTest {

    @Autowired
    CheckoutService checkout;

    @Autowired
    OutboxRelay relay;

    @Autowired
    ExternalPaymentClient provider;

    @BeforeEach
    void stock() {
        provider.charges().clear();
        jdbc.update("INSERT INTO inventory_item (sku, stock, version) VALUES ('SKU-1', 1, 0)");
    }

    @Test
    void callInsideTransaction_orderRolledBack_butCustomerWasCharged() {
        assertThatThrownBy(() -> checkout.checkoutCallingProviderInsideTransaction("SKU-1", 5))
                .isInstanceOf(IllegalStateException.class);

        assertThat(count("purchase_order")).isZero();
        assertThat(provider.charges()).hasSize(1); // money taken for an order that does not exist
    }

    @Test
    void callInsideTransaction_holdsADatabaseConnectionDuringTheCall() {
        checkout.checkoutCallingProviderInsideTransaction("SKU-1", 1);

        assertThat(provider.busyConnectionsDuringLastCall()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void afterCommitCallback_failureMeansNoCharge() {
        assertThatThrownBy(() -> checkout.checkoutChargingAfterCommit("SKU-1", 5))
                .isInstanceOf(IllegalStateException.class);
        assertThat(provider.charges()).isEmpty();
    }

    @Test
    void afterCommitCallback_successMeansCharge() {
        checkout.checkoutChargingAfterCommit("SKU-1", 1);
        assertThat(provider.charges()).hasSize(1);
    }

    @Test
    void outbox_failureLeavesNothingToSend() {
        assertThatThrownBy(() -> checkout.checkoutWithOutbox("SKU-1", 5)).isInstanceOf(IllegalStateException.class);

        assertThat(count("outbox_message")).isZero();
        assertThat(relay.relayPending()).isZero();
        assertThat(provider.charges()).isEmpty();
    }

    @Test
    void outbox_successIsDeliveredByTheRelayExactlyOnce() {
        checkout.checkoutWithOutbox("SKU-1", 1);
        assertThat(provider.charges()).isEmpty(); // nothing sent yet

        assertThat(relay.relayPending()).isEqualTo(1);
        assertThat(relay.relayPending()).isZero(); // already marked sent
        assertThat(provider.charges()).hasSize(1);
    }
}
