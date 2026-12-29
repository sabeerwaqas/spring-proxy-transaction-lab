package com.txlab.exp11_nested;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.NestedTransactionNotSupportedException;

/** Experiment 11: NESTED depends on the transaction manager. */
class Exp11NestedTest extends LabIntegrationTest {

    @Autowired
    NestedJpaService jpa;

    @Autowired
    NestedJdbcDemo jdbcDemo;

    @Test
    void jpaTransactionManager_refusesNested() {
        assertThatThrownBy(() -> jpa.outerCallsNested())
                .isInstanceOf(NestedTransactionNotSupportedException.class)
                .satisfies(e -> System.out.println("NESTED with JPA: " + e.getMessage()));
        assertThat(count("audit_log")).isZero(); // the outer transaction rolled back as well
    }

    @Test
    void jdbcSavepoint_failedNestedStepIsUndone_outerCommits() {
        jdbcDemo.outerSurvivesFailedNestedStep();

        assertThat(jdbc.queryForList("SELECT message FROM audit_log ORDER BY id", String.class))
                .containsExactly("outer", "outer-after");
    }

    @Test
    void jdbcSavepoint_nestedWorkIsLostIfOuterRollsBack() {
        assertThatThrownBy(() -> jdbcDemo.outerFailsAfterNestedSucceeded()).isInstanceOf(IllegalStateException.class);
        assertThat(count("audit_log")).isZero();
    }
}
