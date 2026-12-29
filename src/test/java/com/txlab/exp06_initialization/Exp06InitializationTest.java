package com.txlab.exp06_initialization;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Experiment 06: transactions during bean initialisation. */
class Exp06InitializationTest extends LabIntegrationTest {

    @Autowired
    InitTimeCaller caller;

    @Autowired
    TransactionalPostConstructBean transactionalInit;

    @Test
    void postConstruct_callingOwnTransactionalMethod_noTransaction() {
        assertThat(caller.ownMethodFromPostConstruct().active()).isFalse();
    }

    @Test
    void postConstruct_callingAnotherBean_hasTransaction() {
        // The dependency was fully built (proxy included) before it was injected into us.
        assertThat(caller.otherBeanFromPostConstruct().active()).isTrue();
    }

    @Test
    void transactionalOnThePostConstructMethodItself_isIgnored() {
        // Spring calls init() on the raw object, before the proxy around it even exists.
        assertThat(transactionalInit.seenDuringInit().active()).isFalse();
    }

    @Test
    void afterStartup_selfInvocationStillHasNoTransaction_otherBeanDoes() {
        // Timing is not the problem: the call path is.
        assertThat(caller.ownMethodWhenReady().active()).isFalse();
        assertThat(caller.otherBeanWhenReady().active()).isTrue();
    }
}
