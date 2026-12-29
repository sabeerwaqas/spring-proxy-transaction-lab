package com.txlab.exp01_proxy_basics;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.LabIntegrationTest;
import com.txlab.domain.AccountRepository;
import com.txlab.support.ProxyInspector;

import java.lang.reflect.Proxy;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Experiment 01: which objects does Spring hand you, and which of them are proxies?
 * Worksheet: docs/experiments/exp01-proxy-basics.md (predict before reading the assertions).
 */
class Exp01ProxyBasicsTest extends LabIntegrationTest {

    @Autowired
    GreetingService greetingService;

    @Autowired
    AccountOpeningService accountOpeningService;

    @Autowired
    AccountRepository accountRepository;

    @Test
    void printWhatSpringInjected() {
        AccountOpeningService handMade = new AccountOpeningService(accountRepository);
        System.out.println(ProxyInspector.describe("A: injected GreetingService", greetingService));
        System.out.println(ProxyInspector.describe("B: injected AccountOpeningService", accountOpeningService));
        System.out.println(ProxyInspector.describe("C: injected AccountRepository", accountRepository));
        System.out.println(ProxyInspector.describe("D: new AccountOpeningService(...)", handMade));
    }

    @Test
    void A_beanWithoutAdviceIsYourOwnClass() {
        assertThat(AopUtils.isAopProxy(greetingService)).isFalse();
        assertThat(greetingService.getClass()).isEqualTo(GreetingService.class);
    }

    @Test
    void B_beanWithTransactionalMethodIsCglibSubclass() {
        assertThat(AopUtils.isCglibProxy(accountOpeningService)).isTrue();
        assertThat(accountOpeningService.getClass().getName()).contains("$$SpringCGLIB$$");
        // A CGLIB proxy is a generated SUBCLASS of your class, so it can be injected wherever your class is expected.
        assertThat(accountOpeningService.getClass().getSuperclass()).isEqualTo(AccountOpeningService.class);
    }

    @Test
    void C_repositoryIsJdkProxyOverSimpleJpaRepository() {
        assertThat(AopUtils.isJdkDynamicProxy(accountRepository)).isTrue();
        assertThat(Proxy.isProxyClass(accountRepository.getClass())).isTrue();
        assertThat(AopUtils.getTargetClass(accountRepository).getSimpleName()).isEqualTo("SimpleJpaRepository");
    }

    @Test
    void D_objectCreatedWithNewIsNeverAProxy() {
        AccountOpeningService handMade = new AccountOpeningService(accountRepository);
        assertThat(AopUtils.isAopProxy(handMade)).isFalse();
        assertThat(handMade.getClass()).isEqualTo(AccountOpeningService.class);
    }
}
