package com.txlab.exp16_async;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;
import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 16: work that runs on another thread. */
@Service
public class AsyncWorker {

    private final AccountRepository accounts;

    public AsyncWorker(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Async
    public CompletableFuture<TxSnapshot> plainAsync() {
        return CompletableFuture.completedFuture(TxSnapshot.capture());
    }

    /** @Async + @Transactional: the async interceptor runs first, so the transaction starts on the NEW thread. */
    @Async
    @Transactional
    public CompletableFuture<TxSnapshot> openAccountAsync(String owner) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        return CompletableFuture.completedFuture(TxSnapshot.capture());
    }

    @Async
    public CompletableFuture<Long> countAccountsAsync() {
        return CompletableFuture.completedFuture(accounts.count());
    }
}
