package com.insurbridge.customercenter.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class MaintenanceHealthIndicator implements HealthIndicator {

    @Value("${customer.maintenance:false}")
    private boolean maintenance;

    @Override
    public Health health() {
        if (maintenance) {
            return Health.outOfService()
                    .withDetail("raison", "Instance en maintenance : création de clients suspendue")
                    .build();
        }
        return Health.up()
                .withDetail("raison", "Création de clients ouverte")
                .build();
    }
}