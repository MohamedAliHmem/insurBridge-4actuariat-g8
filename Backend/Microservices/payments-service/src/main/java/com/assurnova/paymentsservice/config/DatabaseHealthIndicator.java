package com.assurnova.paymentsservice.config;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component("paymentsDb")
public class DatabaseHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;

    public DatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        try (var connection = dataSource.getConnection()) {
            if (connection.isValid(1)) {
                return Health.up().withDetail("database", "MySQL payments_db").build();
            }
            return Health.down().withDetail("reason", "connexion invalide").build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}