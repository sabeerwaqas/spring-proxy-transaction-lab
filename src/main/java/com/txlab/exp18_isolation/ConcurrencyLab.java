package com.txlab.exp18_isolation;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.domain.InventoryItem;
import com.txlab.domain.InventoryItemRepository;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Experiment 18: two transactions at the same time. Transaction A runs on the calling thread; transaction B
 * runs on a second thread (so on a second connection) at a precisely chosen moment inside A.
 * TransactionTemplate (programmatic transactions) makes that timing explicit.
 */
@Component
public class ConcurrencyLab {

    private final PlatformTransactionManager transactionManager;
    private final JdbcTemplate jdbc;
    private final AccountRepository accounts;
    private final InventoryItemRepository inventory;
    private final ExecutorService otherThread = Executors.newSingleThreadExecutor();

    public ConcurrencyLab(PlatformTransactionManager transactionManager, JdbcTemplate jdbc,
            AccountRepository accounts, InventoryItemRepository inventory) {
        this.transactionManager = transactionManager;
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.inventory = inventory;
    }

    /** A reads the balance twice; between the reads, B adds 50 and COMMITS. Returns A's two reads. */
    public BigDecimal[] readTwiceWhileOtherTransactionCommits(Long id, int isolationLevel) {
        TransactionTemplate a = new TransactionTemplate(transactionManager);
        a.setIsolationLevel(isolationLevel);
        return a.execute(status -> {
            BigDecimal first = balance(id);
            runInOtherTransaction(() -> jdbc.update("UPDATE account SET balance = balance + 50 WHERE id = ?", id));
            BigDecimal second = balance(id);
            return new BigDecimal[] {first, second};
        });
    }

    /** Read-modify-write without locking. A reads, B deposits 10 and commits, A deposits 10 and commits. */
    public void lostUpdate(Long id) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            Account account = accounts.findById(id).orElseThrow();
            runInOtherTransaction(() -> accounts.findById(id).orElseThrow().deposit(BigDecimal.TEN));
            account.deposit(BigDecimal.TEN); // based on the value A read BEFORE B's commit
        });
    }

    /**
     * Same, with SELECT ... FOR UPDATE. B tries to lock the row while A holds it, so B must wait.
     * Returns whether B was still blocked when A was about to commit.
     */
    public boolean pessimisticLock(Long id) throws Exception {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        Future<?>[] b = new Future<?>[1];
        Boolean bWasBlocked = tx.execute(status -> {
            Account account = accounts.findForUpdate(id).orElseThrow();
            b[0] = otherThread.submit(() -> tx.executeWithoutResult(
                    s -> accounts.findForUpdate(id).orElseThrow().deposit(BigDecimal.TEN)));
            sleep(500);
            boolean blocked = !b[0].isDone();
            account.deposit(BigDecimal.TEN);
            return blocked;
        });
        b[0].get(10, TimeUnit.SECONDS); // B continues after A commits and sees A's value
        return bWasBlocked;
    }

    /** Inventory has @Version. A reads stock, B reserves 1 and commits, A reserves 1 and tries to commit. */
    public void optimisticLock(String sku) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            InventoryItem item = inventory.findBySku(sku).orElseThrow();
            runInOtherTransaction(() -> inventory.findBySku(sku).orElseThrow().reserve(1));
            item.reserve(1); // UPDATE ... WHERE id=? AND version=<old> matches 0 rows -> exception at flush
        });
    }

    private BigDecimal balance(Long id) {
        return jdbc.queryForObject("SELECT balance FROM account WHERE id = ?", BigDecimal.class, id);
    }

    private void runInOtherTransaction(Runnable work) {
        try {
            otherThread.submit(() -> new TransactionTemplate(transactionManager).executeWithoutResult(s -> work.run()))
                    .get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static final int REPEATABLE_READ = TransactionDefinition.ISOLATION_REPEATABLE_READ;
    public static final int READ_COMMITTED = TransactionDefinition.ISOLATION_READ_COMMITTED;
}
