package com.txlab.exp17_events_scheduling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 17: event listeners and transaction phases. */
class Exp17EventsTest extends LabIntegrationTest {

    @Autowired
    AccountOpeningWithEvents service;

    @Autowired
    AccountEventListeners listeners;

    @BeforeEach
    void clearLog() {
        listeners.log().clear();
    }

    private List<String> auditMessages() {
        return jdbc.queryForList("SELECT message FROM audit_log ORDER BY id", String.class);
    }

    @Test
    void commit_runsImmediateListenerInsideTx_thenAfterCommitListeners() {
        service.open("alice", false);

        System.out.println("log: " + listeners.log() + ", audit rows: " + auditMessages());
        assertThat(listeners.log()).startsWith("immediately active=true");
        assertThat(listeners.log()).contains("afterCommit-plain", "afterCommit-requiresNew");
        assertThat(listeners.log()).doesNotContain("afterRollback");
    }

    @Test
    void afterCommit_onlyTheRequiresNewWriteIsSaved() {
        service.open("alice", false);

        assertThat(auditMessages()).containsExactly("after-commit requires-new: alice");
    }

    @Test
    void rollback_afterCommitListenersNeverRun() {
        assertThatThrownBy(() -> service.open("alice", true)).isInstanceOf(IllegalStateException.class);

        assertThat(listeners.log()).containsExactly("immediately active=true", "afterRollback");
        assertThat(accountExists("alice")).isFalse();
        assertThat(auditMessages()).isEmpty();
    }

    @Test
    void exceptionInImmediateListener_rollsBackThePublisher() {
        assertThatThrownBy(() -> service.open("reject-me", false)).isInstanceOf(IllegalStateException.class);

        assertThat(accountExists("reject-me")).isFalse();
    }

    @Test
    void publishedOutsideTransaction_transactionalListenersAreSkipped() {
        service.publishWithoutTransaction("alice");

        assertThat(listeners.log()).containsExactly("immediately active=false");
    }
}
