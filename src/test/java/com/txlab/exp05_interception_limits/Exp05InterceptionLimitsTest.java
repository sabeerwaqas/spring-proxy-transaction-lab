package com.txlab.exp05_interception_limits;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.domain.AccountRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.AopTestUtils;

/** Experiment 05: method kinds, `new`, and calling the target directly. Spring Framework 7, CGLIB proxy. */
class Exp05InterceptionLimitsTest extends LabIntegrationTest {

    @Autowired
    LimitsService service;

    @Autowired
    AccountRepository accounts;

    @Test
    void publicMethod_intercepted() {
        assertThat(service.publicMethod().active()).isTrue();
    }

    @Test
    void protectedMethod_intercepted_sinceSpring6() {
        assertThat(service.protectedMethod().active()).isTrue();
    }

    @Test
    void packagePrivateMethod_intercepted_sinceSpring6() {
        assertThat(service.packagePrivateMethod().active()).isTrue();
    }

    @Test
    void finalMethod_notIntercepted() {
        assertThat(service.finalMethod().active()).isFalse();
    }

    @Test
    void finalMethod_runsOnTheProxyInstanceWhoseFieldsAreNull() {
        // The proxy object was created without running your constructor, so its `accounts` field is null.
        assertThatThrownBy(() -> service.finalMethodUsingAField()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void staticMethod_notIntercepted() {
        assertThat(LimitsService.staticMethod().active()).isFalse();
    }

    @Test
    void privateMethod_notIntercepted() {
        assertThat(service.callsPrivateMethod().active()).isFalse();
    }

    @Test
    void objectCreatedWithNew_notIntercepted() {
        assertThat(new LimitsService(accounts).publicMethod().active()).isFalse();
    }

    @Test
    void targetBehindTheProxy_notIntercepted() {
        LimitsService target = AopTestUtils.getTargetObject(service);
        assertThat(target.publicMethod().active()).isFalse();
    }
}
