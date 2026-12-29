package com.txlab.exp20_multiple_tx_managers;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;

import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 20: writes to BOTH databases, then fails. Registered as a bean by TwoTransactionManagersConfig.
 * A transaction manager controls exactly one resource; the annotation picks which one.
 */
public class MonthEndService {

    private final AccountRepository accounts;   // main database, via JPA
    private final ReportingDatabase reporting;  // reporting database, via JDBC

    public MonthEndService(AccountRepository accounts, ReportingDatabase reporting) {
        this.accounts = accounts;
        this.reporting = reporting;
    }

    /** Uses the @Primary manager (JPA, main database). */
    @Transactional
    public void closeMonthWithDefaultManager(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        reporting.insert("month closed for " + owner);
        throw new IllegalStateException("month-end failed");
    }

    /** Uses the reporting database's manager. */
    @Transactional("reportingTransactionManager")
    public void closeMonthWithReportingManager(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        reporting.insert("month closed for " + owner);
        throw new IllegalStateException("month-end failed");
    }
}
