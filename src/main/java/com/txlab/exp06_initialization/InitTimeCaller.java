package com.txlab.exp06_initialization;

import com.txlab.support.TxSnapshot;

import jakarta.annotation.PostConstruct;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 06: transactional calls made while the application starts. It records what it sees;
 * the test reads the records afterwards.
 */
@Component
public class InitTimeCaller {

    private final InitTimeTarget target;

    private TxSnapshot ownMethodFromPostConstruct;
    private TxSnapshot otherBeanFromPostConstruct;
    private TxSnapshot ownMethodWhenReady;
    private TxSnapshot otherBeanWhenReady;

    public InitTimeCaller(InitTimeTarget target) {
        this.target = target;
    }

    @PostConstruct
    void init() {
        ownMethodFromPostConstruct = this.ownTransactionalMethod();
        otherBeanFromPostConstruct = target.probe();
    }

    /** Runs after startup is complete. Note: still a `this.` call for the first line. */
    @EventListener(ApplicationReadyEvent.class)
    public void whenReady() {
        ownMethodWhenReady = this.ownTransactionalMethod();
        otherBeanWhenReady = target.probe();
    }

    @Transactional
    public TxSnapshot ownTransactionalMethod() {
        return TxSnapshot.capture();
    }

    public TxSnapshot ownMethodFromPostConstruct() {
        return ownMethodFromPostConstruct;
    }

    public TxSnapshot otherBeanFromPostConstruct() {
        return otherBeanFromPostConstruct;
    }

    public TxSnapshot ownMethodWhenReady() {
        return ownMethodWhenReady;
    }

    public TxSnapshot otherBeanWhenReady() {
        return otherBeanWhenReady;
    }
}
