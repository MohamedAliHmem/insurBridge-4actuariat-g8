package com.assurnova.claimscenter.config;

import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.enums.RiskLevel;
import com.assurnova.claimscenter.repository.ClaimRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Mesures métier de MS3, relues dans claims_db à chaque passage de Prometheus :
 * insurbridge_claims{status}, insurbridge_claims_risk{level} et insurbridge_claims_approved_amount.
 */
@Configuration
public class ClaimMetricsConfig {

    @Bean
    public MeterBinder claimMetrics(ClaimRepository repository) {
        return registry -> {
            for (ClaimStatus status : ClaimStatus.values()) {
                Gauge.builder("insurbridge.claims", repository, r -> r.countByStatus(status))
                        .description("Nombre de sinistres par statut")
                        .tag("status", status.name())
                        .register(registry);
            }
            for (RiskLevel level : RiskLevel.values()) {
                Gauge.builder("insurbridge.claims.risk", repository, r -> r.countByRiskLevel(level))
                        .description("Nombre de sinistres par niveau de risque")
                        .tag("level", level.name())
                        .register(registry);
            }
            // MS5 n'a pas encore répondu pour ces sinistres
            Gauge.builder("insurbridge.claims.risk", repository, ClaimRepository::countByRiskLevelIsNull)
                    .description("Nombre de sinistres par niveau de risque")
                    .tag("level", "PENDING")
                    .register(registry);
            Gauge.builder("insurbridge.claims.approved.amount", repository, r -> r.totalApprovedAmount().doubleValue())
                    .description("Total des montants approuvés, en TND")
                    .register(registry);
        };
    }
}
