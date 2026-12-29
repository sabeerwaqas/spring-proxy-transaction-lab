package com.txlab.exp06_initialization;

import com.txlab.support.TxSnapshot;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 06: what if the @PostConstruct method itself is annotated @Transactional? */
@Component
public class TransactionalPostConstructBean {

    private TxSnapshot seenDuringInit;

    @PostConstruct
    @Transactional
    void init() {
        seenDuringInit = TxSnapshot.capture();
    }

    public TxSnapshot seenDuringInit() {
        return seenDuringInit;
    }
}
