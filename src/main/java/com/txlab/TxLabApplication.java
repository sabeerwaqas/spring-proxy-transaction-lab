package com.txlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Note what is NOT here: no @EnableTransactionManagement, no @EnableAspectJAutoProxy.
 * Spring Boot's auto-configuration turns both on for us. Experiment 02 shows how to prove that.
 */
@SpringBootApplication
public class TxLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(TxLabApplication.class, args);
    }
}
