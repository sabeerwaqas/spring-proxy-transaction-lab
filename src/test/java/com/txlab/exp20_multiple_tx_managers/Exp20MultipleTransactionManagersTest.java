package com.txlab.exp20_multiple_tx_managers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;

/** Experiment 20: two databases, two transaction managers, no shared transaction. */
@Import(TwoTransactionManagersConfig.class)
class Exp20MultipleTransactionManagersTest extends LabIntegrationTest {

    @Autowired
    MonthEndService service;

    @Autowired
    ReportingDatabase reporting;

    @Autowired
    ApplicationContext context;

    @BeforeEach
    void clearReporting() {
        reporting.clear();
    }

    @Test
    void exactlyOurTwoManagersExist() {
        assertThat(context.getBeansOfType(PlatformTransactionManager.class).keySet())
                .containsExactlyInAnyOrder("transactionManager", "reportingTransactionManager");
    }

    @Test
    void defaultManager_rollsBackMainDatabase_reportingWriteSurvives() {
        assertThatThrownBy(() -> service.closeMonthWithDefaultManager("alice")).isInstanceOf(IllegalStateException.class);

        assertThat(accountExists("alice")).isFalse();
        assertThat(reporting.count()).isEqualTo(1); // auto-committed: no transaction on that database
    }

    @Test
    void reportingManager_rollsBackReporting_mainDatabaseWriteSurvives() {
        assertThatThrownBy(() -> service.closeMonthWithReportingManager("alice"))
                .isInstanceOf(IllegalStateException.class);

        assertThat(reporting.count()).isZero();
        assertThat(accountExists("alice")).isTrue(); // repository save() committed in its own JPA transaction
    }
}
