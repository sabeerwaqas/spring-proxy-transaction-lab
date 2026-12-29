package com.txlab;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Smoke test: the context starts, Flyway created the table, and a row really reaches MariaDB. */
class FoundationTest extends LabIntegrationTest {

    @Autowired
    AccountRepository accounts;

    @Test
    void savedAccountIsVisibleWithPlainSql() {
        accounts.save(new Account("alice", new BigDecimal("100.00")));

        // Read with plain JDBC, not JPA: this is what is actually in the database.
        BigDecimal balance = jdbc.queryForObject(
                "SELECT balance FROM account WHERE owner = 'alice'", BigDecimal.class);

        assertThat(balance).isEqualByComparingTo("100.00");
    }
}
