package com.txlab.exp13_persistence_context;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.LabIntegrationTest;
import com.txlab.domain.Account;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 13: persistence context, dirty checking, flush vs commit. */
class Exp13PersistenceContextTest extends LabIntegrationTest {

    @Autowired
    PersistenceContextService service;

    @Test
    void flushSendsSql_butOnlyCommitMakesItVisibleToOthers() {
        Long id = createAccount("alice", "100.00");

        FlushReport r = service.flushIsNotCommit(id);

        assertThat(r.entityInMemory()).isEqualByComparingTo("150.00");
        assertThat(r.sameConnectionBeforeFlush()).isEqualByComparingTo("100.00"); // change only in memory
        assertThat(r.sameConnectionAfterFlush()).isEqualByComparingTo("150.00");  // UPDATE sent, our tx sees it
        assertThat(r.otherConnectionAfterFlush()).isEqualByComparingTo("100.00"); // not committed yet
        assertThat(balanceOf(id)).isEqualByComparingTo("150.00");                 // committed on return
    }

    @Test
    void jpqlQueryTriggersAutoFlush() {
        Long id = createAccount("alice", "100.00");

        BigDecimal[] r = service.autoFlushBeforeQuery(id);

        assertThat(r[0]).isEqualByComparingTo("100.00");
        assertThat(r[1]).isEqualByComparingTo("150.00");
    }

    @Test
    void firstLevelCache_sameRowSameObject() {
        Long id = createAccount("alice", "100.00");
        assertThat(service.sameObjectForSameRow(id)).isTrue();
    }

    @Test
    void sqlChangeBehindHibernatesBack_isInvisibleUntilRefresh() {
        Long id = createAccount("alice", "100.00");

        BigDecimal[] r = service.staleEntityAfterSqlUpdate(id);

        assertThat(r[0]).isEqualByComparingTo("100.00"); // second findById served from the cache
        assertThat(r[1]).isEqualByComparingTo("999.00"); // refresh() re-reads the row
    }

    @Test
    void changingAnEntityAfterTheTransaction_doesNothing() {
        Long id = createAccount("alice", "100.00");

        Account detached = service.load(id);
        detached.deposit(new BigDecimal("50.00"));

        assertThat(balanceOf(id)).isEqualByComparingTo("100.00");
    }
}
