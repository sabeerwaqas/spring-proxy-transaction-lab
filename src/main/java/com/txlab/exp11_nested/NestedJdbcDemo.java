package com.txlab.exp11_nested;

import javax.sql.DataSource;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Experiment 11: NESTED with a DataSourceTransactionManager, which implements it with JDBC savepoints.
 *
 * <p>The manager is created with `new`, NOT registered as a bean: a second PlatformTransactionManager bean
 * would make Spring Boot back off from auto-configuring the JPA one (see experiment 20).
 */
@Component
public class NestedJdbcDemo {

    private final JdbcTemplate jdbc;
    private final TransactionTemplate outer;
    private final TransactionTemplate nested;

    public NestedJdbcDemo(DataSource dataSource) {
        DataSourceTransactionManager manager = new DataSourceTransactionManager(dataSource);
        this.jdbc = new JdbcTemplate(dataSource);
        this.outer = new TransactionTemplate(manager);
        this.nested = new TransactionTemplate(manager);
        this.nested.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);
    }

    /** Outer inserts, nested inserts then fails, outer catches and continues. */
    public void outerSurvivesFailedNestedStep() {
        outer.executeWithoutResult(status -> {
            insertAudit("outer");
            try {
                nested.executeWithoutResult(inner -> {
                    insertAudit("nested");
                    throw new IllegalStateException("nested step failed"); // -> ROLLBACK TO SAVEPOINT
                });
            } catch (IllegalStateException ignored) {
            }
            insertAudit("outer-after");
        });
    }

    /** Nested succeeds, then the OUTER fails: what happens to the nested work? */
    public void outerFailsAfterNestedSucceeded() {
        outer.executeWithoutResult(status -> {
            insertAudit("outer");
            nested.executeWithoutResult(inner -> insertAudit("nested")); // RELEASE SAVEPOINT, not a commit
            throw new IllegalStateException("outer failed");
        });
    }

    private void insertAudit(String message) {
        jdbc.update("INSERT INTO audit_log (message, created_at) VALUES (?, NOW(6))", message);
    }
}
