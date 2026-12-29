package com.txlab.exp15_lazy_loading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.domain.Payment;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 15: lazy loading outside the transaction. */
class Exp15LazyLoadingTest extends LabIntegrationTest {

    @Autowired
    PaymentQueryService service;

    Long accountId;
    Long paymentId;

    @BeforeEach
    void createPayment() {
        accountId = createAccount("alice", "100.00");
        jdbc.update("INSERT INTO payment (reference, account_id, amount, status) VALUES ('PAY-1', ?, 10, 'NEW')",
                accountId);
        paymentId = jdbc.queryForObject("SELECT id FROM payment WHERE reference = 'PAY-1'", Long.class);
    }

    @Test
    void touchingLazyAssociationAfterTransaction_fails() {
        Payment payment = service.findEntity(paymentId);

        assertThatThrownBy(() -> payment.getAccount().getOwner()).isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void idOfLazyProxyIsKnownWithoutLoading() {
        Payment payment = service.findEntity(paymentId);

        assertThat(payment.getAccount().getId()).isEqualTo(accountId); // the foreign key is already in the payment row
    }

    @Test
    void fix1_mapInsideTransaction() {
        assertThat(service.findView(paymentId).accountOwner()).isEqualTo("alice");
    }

    @Test
    void fix2_joinFetch() {
        assertThat(service.findWithAccount(paymentId).getAccount().getOwner()).isEqualTo("alice");
    }
}
