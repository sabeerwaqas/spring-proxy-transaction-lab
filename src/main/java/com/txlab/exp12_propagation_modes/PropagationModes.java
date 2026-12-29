package com.txlab.exp12_propagation_modes;

import com.txlab.support.TxSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 12: the remaining propagation modes. Each just reports what it sees. */
@Service
public class PropagationModes {

    /** Must be called inside a transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public TxSnapshot mandatory() {
        return TxSnapshot.capture();
    }

    /** Joins one if there is one; otherwise runs without. */
    @Transactional(propagation = Propagation.SUPPORTS)
    public TxSnapshot supports() {
        return TxSnapshot.capture();
    }

    /** Suspends the caller's transaction and runs without one. */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public TxSnapshot notSupported() {
        return TxSnapshot.capture();
    }

    /** Must NOT be called inside a transaction. */
    @Transactional(propagation = Propagation.NEVER)
    public TxSnapshot never() {
        return TxSnapshot.capture();
    }
}
