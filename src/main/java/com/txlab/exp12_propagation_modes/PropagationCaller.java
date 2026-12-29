package com.txlab.exp12_propagation_modes;

import com.txlab.support.TxSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 12: calls each mode from INSIDE a transaction. */
@Service
public class PropagationCaller {

    private final PropagationModes modes;

    public PropagationCaller(PropagationModes modes) {
        this.modes = modes;
    }

    @Transactional
    public TxSnapshot mandatory() {
        return modes.mandatory();
    }

    @Transactional
    public TxSnapshot supports() {
        return modes.supports();
    }

    @Transactional
    public TxSnapshot notSupported() {
        return modes.notSupported();
    }

    @Transactional
    public TxSnapshot never() {
        return modes.never();
    }
}
