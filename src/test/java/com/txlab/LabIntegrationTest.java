package com.txlab;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Base class for every experiment: full Spring context, real MariaDB (database txlab_test).
 *
 * <p><b>Deliberately NOT @Transactional.</b> A test annotated with @Transactional runs inside one transaction
 * that is rolled back at the end. That would hide exactly what this lab studies: whether YOUR code commits or
 * rolls back. So every test starts from empty tables instead, and checks results with plain SQL.
 *
 * <p>The test thread itself has no transaction, so {@link #jdbc} sees only COMMITTED data: it is the
 * "independent observer" of what really reached the database.
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class LabIntegrationTest {

    /** Child tables first, because of foreign keys. */
    private static final String[] TABLES = {
            "outbox_message", "audit_log", "payment", "purchase_order", "inventory_item", "account"};

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void emptyAllTables() {
        for (String table : TABLES) {
            jdbc.update("DELETE FROM " + table);
        }
    }

    protected int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    protected Long createAccount(String owner, String balance) {
        jdbc.update("INSERT INTO account (owner, balance) VALUES (?, ?)", owner, new BigDecimal(balance));
        return jdbc.queryForObject("SELECT id FROM account WHERE owner = ?", Long.class, owner);
    }

    protected BigDecimal balanceOf(Long accountId) {
        return jdbc.queryForObject("SELECT balance FROM account WHERE id = ?", BigDecimal.class, accountId);
    }

    protected boolean accountExists(String owner) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM account WHERE owner = ?", Integer.class, owner) > 0;
    }
}
