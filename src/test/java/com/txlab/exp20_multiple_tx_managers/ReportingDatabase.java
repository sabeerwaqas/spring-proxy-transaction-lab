package com.txlab.exp20_multiple_tx_managers;

import javax.sql.DataSource;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/**
 * Experiment 20: a second, separate database (txlab_reporting). Wrapped in its own class on purpose: a second
 * DataSource or JdbcTemplate BEAN would make Spring Boot back off from auto-configuring the main ones.
 */
public class ReportingDatabase {

    private final DataSource dataSource;
    private final JdbcTemplate jdbc;

    public ReportingDatabase(String url, String user, String password) {
        this.dataSource = new DriverManagerDataSource(url, user, password);
        this.jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("CREATE TABLE IF NOT EXISTS report_entry (id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                + "message VARCHAR(255) NOT NULL) ENGINE = InnoDB");
    }

    public DataSource dataSource() {
        return dataSource;
    }

    public void insert(String message) {
        jdbc.update("INSERT INTO report_entry (message) VALUES (?)", message);
    }

    public int count() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM report_entry", Integer.class);
    }

    public void clear() {
        jdbc.update("DELETE FROM report_entry");
    }
}
