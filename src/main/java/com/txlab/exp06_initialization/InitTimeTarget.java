package com.txlab.exp06_initialization;

import com.txlab.support.TxSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 06: an ordinary transactional bean that other beans call during their startup. */
@Service
public class InitTimeTarget {

    @Transactional
    public TxSnapshot probe() {
        return TxSnapshot.capture();
    }
}
