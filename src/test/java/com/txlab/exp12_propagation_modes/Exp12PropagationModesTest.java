package com.txlab.exp12_propagation_modes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.support.TxSnapshot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.IllegalTransactionStateException;

/** Experiment 12: MANDATORY, SUPPORTS, NOT_SUPPORTED, NEVER, from outside and from inside a transaction. */
class Exp12PropagationModesTest extends LabIntegrationTest {

    @Autowired
    PropagationModes modes;    // called from the test thread: no transaction

    @Autowired
    PropagationCaller caller;  // calls the same methods from inside a transaction

    @Test
    void mandatory() {
        assertThatThrownBy(() -> modes.mandatory()).isInstanceOf(IllegalTransactionStateException.class);
        assertThat(caller.mandatory().shortName()).isEqualTo("PropagationCaller.mandatory");
    }

    @Test
    void supports() {
        TxSnapshot alone = modes.supports();
        assertThat(alone.active()).isFalse();
        // No real transaction, but Spring still opened a synchronization scope (one EntityManager for the call).
        assertThat(alone.synchronizationActive()).isTrue();

        assertThat(caller.supports().shortName()).isEqualTo("PropagationCaller.supports");
    }

    @Test
    void notSupported() {
        assertThat(modes.notSupported().active()).isFalse();
        assertThat(caller.notSupported().active()).isFalse(); // caller's transaction suspended
    }

    @Test
    void never() {
        assertThat(modes.never().active()).isFalse();
        assertThatThrownBy(() -> caller.never()).isInstanceOf(IllegalTransactionStateException.class);
    }
}
