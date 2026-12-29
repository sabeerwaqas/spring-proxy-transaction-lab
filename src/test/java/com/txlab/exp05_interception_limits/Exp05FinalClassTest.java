package com.txlab.exp05_interception_limits;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.AopConfigException;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 05, final classes. A final class with @Transactional would stop the whole lab application
 * from starting, so it is demonstrated in a tiny Spring context built inside this test (no Spring Boot, no DB).
 */
class Exp05FinalClassTest {

    interface Worker {
        void work();
    }

    static final class FinalTransactionalWorker implements Worker {
        @Override
        @Transactional
        public void work() {
        }
    }

    @EnableTransactionManagement(proxyTargetClass = true) // what Spring Boot does by default
    static class TxConfig {
    }

    @Test
    void springContextFailsToStart_whenAFinalClassNeedsACglibProxy() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(TxConfig.class);
        context.registerBean(PlatformTransactionManager.class,
                () -> new DataSourceTransactionManager(new DriverManagerDataSource("jdbc:never-used")));
        context.registerBean(FinalTransactionalWorker.class);

        assertThatThrownBy(context::refresh)
                .isInstanceOf(BeanCreationException.class)
                .satisfies(e -> System.out.println("startup failure: " + e.getMessage()))
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void finalClassCanStillGetAJdkProxy_throughItsInterface() {
        ProxyFactory factory = new ProxyFactory(new FinalTransactionalWorker()); // detects the Worker interface
        Object proxy = factory.getProxy();
        assertThat(AopUtils.isJdkDynamicProxy(proxy)).isTrue();
    }

    @Test
    void forcingCglibOnAFinalClassFails() {
        ProxyFactory factory = new ProxyFactory(new FinalTransactionalWorker());
        factory.setProxyTargetClass(true);
        assertThatThrownBy(factory::getProxy).isInstanceOf(AopConfigException.class);
    }
}
