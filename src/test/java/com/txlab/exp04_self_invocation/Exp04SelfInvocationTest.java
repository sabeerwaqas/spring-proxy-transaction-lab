package com.txlab.exp04_self_invocation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.support.TxSnapshot;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 04: self-invocation. */
class Exp04SelfInvocationTest extends LabIntegrationTest {

    @Autowired
    AccountBatchService service;

    @Test
    void calledThroughProxy_rollsBack() {
        assertThatThrownBy(() -> service.openThenFail("alice")).isInstanceOf(IllegalStateException.class);
        assertThat(accountExists("alice")).isFalse();
    }

    @Test
    void calledViaThis_noTransaction_rowSurvivesTheException() {
        assertThatThrownBy(() -> service.openThenFailViaThis("alice")).isInstanceOf(IllegalStateException.class);
        // repository.save() committed in ITS OWN transaction; nothing rolled it back.
        assertThat(accountExists("alice")).isTrue();
    }

    @Test
    void calledViaThis_probeShowsNoTransaction() {
        assertThat(service.transactionalProbe().active()).isTrue();
        assertThat(service.probeViaThis().active()).isFalse();
    }

    @Test
    void requiresNewViaThis_isIgnored_innerRunsInOuterTransaction() {
        List<TxSnapshot> s = service.outerCallsRequiresNewViaThis();
        assertThat(s.get(1).name()).isEqualTo(s.get(0).name());
        assertThat(s.get(1).shortName()).isEqualTo("AccountBatchService.outerCallsRequiresNewViaThis");
    }

    @Test
    void requiresNewViaSelf_isApplied_innerGetsItsOwnTransaction() {
        List<TxSnapshot> s = service.outerCallsRequiresNewViaSelf();
        assertThat(s.get(1).shortName()).isEqualTo("AccountBatchService.requiresNewProbe");
    }

    @Test
    void fix1_otherBean_rollsBack() {
        assertThatThrownBy(() -> service.openThenFailViaOtherBean("alice")).isInstanceOf(IllegalStateException.class);
        assertThat(accountExists("alice")).isFalse();
    }

    @Test
    void fix2_selfReference_rollsBack() {
        assertThatThrownBy(() -> service.openThenFailViaSelfReference("alice")).isInstanceOf(IllegalStateException.class);
        assertThat(accountExists("alice")).isFalse();
    }

    @Test
    void fix3_transactionTemplate_rollsBack() {
        assertThatThrownBy(() -> service.openThenFailViaTransactionTemplate("alice"))
                .isInstanceOf(IllegalStateException.class);
        assertThat(accountExists("alice")).isFalse();
    }
}
