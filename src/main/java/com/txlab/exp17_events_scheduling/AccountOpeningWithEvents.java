package com.txlab.exp17_events_scheduling;

import com.txlab.domain.Account;
import com.txlab.domain.AccountRepository;

import java.math.BigDecimal;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 17: publishes an event from inside (and outside) a transaction. */
@Service
public class AccountOpeningWithEvents {

    private final AccountRepository accounts;
    private final ApplicationEventPublisher events;

    public AccountOpeningWithEvents(AccountRepository accounts, ApplicationEventPublisher events) {
        this.accounts = accounts;
        this.events = events;
    }

    @Transactional
    public void open(String owner, boolean failAfterPublishing) {
        accounts.save(new Account(owner, BigDecimal.ZERO));
        events.publishEvent(new AccountOpenedEvent(owner));
        if (failAfterPublishing) {
            throw new IllegalStateException("failed after publishing");
        }
    }

    public void publishWithoutTransaction(String owner) {
        events.publishEvent(new AccountOpenedEvent(owner));
    }
}
