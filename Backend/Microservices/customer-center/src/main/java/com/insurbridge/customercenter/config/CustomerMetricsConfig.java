package com.insurbridge.customercenter.config;

import com.insurbridge.customercenter.entity.CustomerStatus;
import com.insurbridge.customercenter.repository.CustomerRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Mesure métier de MS1 : le nombre de clients par statut.
 * Prometheus la lit sous le nom insurbridge_customers{status="ACTIVE"}.
 */
@Configuration
public class CustomerMetricsConfig {

    @Bean
    public MeterBinder customersByStatus(CustomerRepository repository) {
        return registry -> {
            for (CustomerStatus status : CustomerStatus.values()) {
                Gauge.builder("insurbridge.customers", repository, r -> r.countByStatus(status))
                        .description("Nombre de clients par statut")
                        .tag("status", status.name())
                        .register(registry);
            }
        };
    }
}
