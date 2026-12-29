package com.txlab.exp16_async;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 16: a transactional method that starts work on other threads. */
@Service
public class AsyncCaller {

    private final AsyncWorker worker;
    private final AccountRepository accounts;

    public AsyncCaller(AsyncWorker worker, AccountRepository accounts) {
        this.worker = worker;
        this.accounts = accounts;
    }

    /** Returns [this thread, @Async thread, plain CompletableFuture thread]. */
    @Transactional
    public List<TxSnapshot> transactionStateOnEachThread() {
        TxSnapshot here = TxSnapshot.capture();
        TxSnapshot async = worker.plainAsync().join();
        TxSnapshot pool = CompletableFuture.supplyAsync(TxSnapshot::capture).join();
        return List.of(here, async, pool);
    }

    /** Returns [count on this thread, count on the @Async thread]. */
    @Transactional
    public long[] countsAfterInsert(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        return new long[] {accounts.count(), worker.countAccountsAsync().join()};
    }

    @Transactional
    public TxSnapshot asyncWriteThenFail(String owner) {
        TxSnapshot async = worker.openAccountAsync(owner + "-async").join();
        accounts.save(new Account(owner, BigDecimal.ZERO));
        if (async != null) {
            throw new IllegalStateException("outer failed");
        }
        return async;
    }
}
