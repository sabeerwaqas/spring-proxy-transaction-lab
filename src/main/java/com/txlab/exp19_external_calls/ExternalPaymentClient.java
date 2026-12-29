package com.txlab.exp19_external_calls;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;

import org.springframework.stereotype.Component;

/**
 * Experiment 19: stands in for a real payment provider's HTTP API. Its list of charges is "the outside world":
 * no database rollback can remove an entry from it. It also records how many pooled DB connections were
 * busy while the "network call" happened.
 */
@Component
public class ExternalPaymentClient {

    private final List<String> charges = new CopyOnWriteArrayList<>();
    private final HikariDataSource pool;
    private volatile int busyConnectionsDuringLastCall;

    public ExternalPaymentClient(DataSource dataSource) {
        this.pool = (HikariDataSource) dataSource;
    }

    public void charge(String reference) {
        busyConnectionsDuringLastCall = pool.getHikariPoolMXBean().getActiveConnections();
        charges.add(reference);
    }

    public List<String> charges() {
        return charges;
    }

    public int busyConnectionsDuringLastCall() {
        return busyConnectionsDuringLastCall;
    }
}
