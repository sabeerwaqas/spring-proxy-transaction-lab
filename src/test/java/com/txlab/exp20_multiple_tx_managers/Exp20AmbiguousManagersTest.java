package com.txlab.exp20_multiple_tx_managers;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 20: two transaction managers and NEITHER is @Primary. The context starts fine; the failure comes
 * at the first @Transactional call, when the interceptor must choose. (Plain Spring context, no database used.)
 */
class Exp20AmbiguousManagersTest {

    public static class Worker {
        @Transactional
        public void work() {
        }
    }

    @EnableTransactionManagement(proxyTargetClass = true)
    static class TxConfig {
    }

    @Test
    void plainTransactionalFailsWhenTheManagerIsAmbiguous() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(TxConfig.class);
            context.registerBean("managerA", PlatformTransactionManager.class,
                    () -> new DataSourceTransactionManager(new DriverManagerDataSource("jdbc:never-used-a")));
            context.registerBean("managerB", PlatformTransactionManager.class,
                    () -> new DataSourceTransactionManager(new DriverManagerDataSource("jdbc:never-used-b")));
            context.registerBean(Worker.class);
            context.refresh();

            Worker worker = context.getBean(Worker.class);
            assertThatThrownBy(worker::work).isInstanceOf(NoUniqueBeanDefinitionException.class);
        }
    }
}
