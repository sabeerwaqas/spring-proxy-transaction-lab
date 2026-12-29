package com.txlab.exp13_persistence_context;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import jakarta.persistence.EntityManager;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 13: the persistence context (Hibernate's first-level cache) vs the database.
 *
 * <p>Three ways to read the balance: the entity object, JdbcTemplate (Spring hands it the SAME connection as the
 * JPA transaction), and a raw connection taken straight from the pool (a DIFFERENT connection, outside the
 * transaction: an independent observer).
 */
@Service
public class PersistenceContextService {

    private static final BigDecimal FIFTY = new BigDecimal("50.00");

    private final AccountRepository accounts;
    private final EntityManager entityManager;
    private final JdbcTemplate jdbc;
    private final DataSource dataSource;

    public PersistenceContextService(AccountRepository accounts, EntityManager entityManager, JdbcTemplate jdbc,
            DataSource dataSource) {
        this.accounts = accounts;
        this.entityManager = entityManager;
        this.jdbc = jdbc;
        this.dataSource = dataSource;
    }

    /** flush = send pending SQL now. commit = make it permanent and visible to others. Not the same thing. */
    @Transactional
    public FlushReport flushIsNotCommit(Long id) {
        Account account = accounts.findById(id).orElseThrow();
        account.deposit(FIFTY);
        BigDecimal before = sqlBalance(id);
        entityManager.flush(); // UPDATE sent on our connection
        BigDecimal after = sqlBalance(id);
        BigDecimal other = balanceOnAnotherConnection(id);
        return new FlushReport(account.getBalance(), before, after, other);
    }

    /** Hibernate flushes automatically before a JPQL query that touches the changed table (FlushMode.AUTO). */
    @Transactional
    public BigDecimal[] autoFlushBeforeQuery(Long id) {
        Account account = accounts.findById(id).orElseThrow();
        account.deposit(FIFTY);
        BigDecimal beforeQuery = sqlBalance(id);
        accounts.findAll(); // JPQL "select a from Account a"
        BigDecimal afterQuery = sqlBalance(id);
        return new BigDecimal[] {beforeQuery, afterQuery};
    }

    /** Within one transaction, the same row is the same Java object. */
    @Transactional(readOnly = true)
    public boolean sameObjectForSameRow(Long id) {
        return accounts.findById(id).orElseThrow() == accounts.findById(id).orElseThrow();
    }

    /** Hibernate trusts its cache: a change made behind its back with SQL is not seen by the loaded entity. */
    @Transactional
    public BigDecimal[] staleEntityAfterSqlUpdate(Long id) {
        Account account = accounts.findById(id).orElseThrow();
        jdbc.update("UPDATE account SET balance = 999 WHERE id = ?", id);
        BigDecimal cached = accounts.findById(id).orElseThrow().getBalance();
        entityManager.refresh(account);
        return new BigDecimal[] {cached, account.getBalance()};
    }

    /** The entity leaves the transaction with the return value: it is DETACHED from then on. */
    @Transactional(readOnly = true)
    public Account load(Long id) {
        return accounts.findById(id).orElseThrow();
    }

    private BigDecimal sqlBalance(Long id) {
        return jdbc.queryForObject("SELECT balance FROM account WHERE id = ?", BigDecimal.class, id);
    }

    private BigDecimal balanceOnAnotherConnection(Long id) {
        try (Connection c = dataSource.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT balance FROM account WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
