package com.txlab.exp20_multiple_tx_managers;

import com.txlab.domain.AccountRepository;

import jakarta.persistence.EntityManagerFactory;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Experiment 20: two transaction managers. Lives in TEST sources and is imported only by the experiment 20
 * test, so the rest of the lab keeps Spring Boot's single auto-configured JpaTransactionManager.
 *
 * <p>Once we declare ANY transaction manager bean, Boot's auto-configured one backs off, so we must declare the
 * JPA one ourselves too. It is named "transactionManager" (the name Spring Data repositories look for by default)
 * and marked @Primary (the one plain @Transactional uses).
 */
@TestConfiguration
public class TwoTransactionManagersConfig {

    @Bean
    ReportingDatabase reportingDatabase() {
        return new ReportingDatabase("jdbc:mariadb://localhost:3310/txlab_reporting", "txlab", "txlab");
    }

    @Bean
    @Primary
    PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean
    PlatformTransactionManager reportingTransactionManager(ReportingDatabase reporting) {
        return new DataSourceTransactionManager(reporting.dataSource());
    }

    @Bean
    MonthEndService monthEndService(AccountRepository accounts, ReportingDatabase reporting) {
        return new MonthEndService(accounts, reporting);
    }
}
