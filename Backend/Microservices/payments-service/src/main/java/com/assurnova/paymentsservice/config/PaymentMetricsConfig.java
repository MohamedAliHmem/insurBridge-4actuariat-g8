package com.assurnova.paymentsservice.config;

import com.assurnova.paymentsservice.enums.CompensationStatus;
import com.assurnova.paymentsservice.enums.PaymentStatus;
import com.assurnova.paymentsservice.repository.CompensationRepository;
import com.assurnova.paymentsservice.repository.PaymentRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Mesures métier de MS4, relues dans payments_db à chaque passage de Prometheus :
 * nombre et montant total des primes (insurbridge_payments) et des indemnisations
 * (insurbridge_compensations), par statut.
 */
@Configuration
public class PaymentMetricsConfig {

    @Bean
    public MeterBinder paymentMetrics(PaymentRepository repository) {
        return registry -> {
            for (PaymentStatus status : PaymentStatus.values()) {
                Gauge.builder("insurbridge.payments", repository, r -> r.countByStatus(status))
                        .description("Nombre de paiements de primes par statut")
                        .tag("status", status.name())
                        .register(registry);
                Gauge.builder("insurbridge.payments.amount", repository, r -> r.totalAmount(status).doubleValue())
                        .description("Total des primes par statut, en TND")
                        .tag("status", status.name())
                        .register(registry);
            }
        };
    }

    @Bean
    public MeterBinder compensationMetrics(CompensationRepository repository) {
        return registry -> {
            for (CompensationStatus status : CompensationStatus.values()) {
                Gauge.builder("insurbridge.compensations", repository, r -> r.countByStatus(status))
                        .description("Nombre d'indemnisations par statut")
                        .tag("status", status.name())
                        .register(registry);
                Gauge.builder("insurbridge.compensations.amount", repository, r -> r.totalAmount(status).doubleValue())
                        .description("Total des indemnisations par statut, en TND")
                        .tag("status", status.name())
                        .register(registry);
            }
        };
    }
}
