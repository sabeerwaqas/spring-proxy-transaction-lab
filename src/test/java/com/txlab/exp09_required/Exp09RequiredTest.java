package com.txlab.exp09_required;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 09: REQUIRED across beans. */
class Exp09RequiredTest extends LabIntegrationTest {

    @Autowired
    TransferService service;

    @Test
    void innerMethodsJoinTheOuterTransaction() {
        Long alice = createAccount("alice", "100.00");
        Long bob = createAccount("bob", "0.00");

        TransferResult r = service.transfer(alice, bob, new BigDecimal("30.00"));

        assertThat(r.debit().name()).isEqualTo(r.transfer().name());
        assertThat(r.credit().name()).isEqualTo(r.transfer().name());
        assertThat(r.transfer().shortName()).isEqualTo("TransferService.transfer");
        assertThat(balanceOf(alice)).isEqualByComparingTo("70.00");
        assertThat(balanceOf(bob)).isEqualByComparingTo("30.00");
    }

    @Test
    void creditFails_debitIsRolledBackToo() {
        Long alice = createAccount("alice", "100.00");

        assertThatThrownBy(() -> service.transfer(alice, -1L, new BigDecimal("30.00")))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(balanceOf(alice)).isEqualByComparingTo("100.00");
    }

    @Test
    void withoutOuterTransaction_eachStepCommitsAlone_moneyDisappears() {
        Long alice = createAccount("alice", "100.00");

        assertThatThrownBy(() -> service.transferWithoutTransaction(alice, -1L, new BigDecimal("30.00")))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(balanceOf(alice)).isEqualByComparingTo("70.00"); // debited, never credited anywhere
    }

    @Test
    void withoutOuterTransaction_eachStepHasItsOwnTransaction() {
        Long alice = createAccount("alice", "100.00");
        Long bob = createAccount("bob", "0.00");

        TransferResult r = service.transferWithoutTransaction(alice, bob, new BigDecimal("30.00"));

        assertThat(r.transfer().active()).isFalse();
        assertThat(r.debit().shortName()).isEqualTo("AccountDebitService.debit");
        assertThat(r.credit().shortName()).isEqualTo("AccountCreditService.credit");
    }
}
