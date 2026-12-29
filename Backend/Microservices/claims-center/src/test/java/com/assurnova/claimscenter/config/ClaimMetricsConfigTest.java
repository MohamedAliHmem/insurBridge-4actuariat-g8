package com.assurnova.claimscenter.config;

import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.enums.RiskLevel;
import com.assurnova.claimscenter.repository.ClaimRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClaimMetricsConfigTest {

    private final ClaimRepository repository = mock(ClaimRepository.class);
    private final SimpleMeterRegistry registry = new SimpleMeterRegistry();

    @Test
    void lesMesuresSuiventLaBase() {
        when(repository.countByStatus(ClaimStatus.SUBMITTED)).thenReturn(2L);
        when(repository.countByRiskLevel(RiskLevel.HIGH)).thenReturn(1L);
        when(repository.countByRiskLevelIsNull()).thenReturn(3L);
        when(repository.totalApprovedAmount()).thenReturn(new BigDecimal("950.50"));

        new ClaimMetricsConfig().claimMetrics(repository).bindTo(registry);

        assertThat(gauge("insurbridge.claims", "status", "SUBMITTED")).isEqualTo(2);
        assertThat(gauge("insurbridge.claims", "status", "CLOSED")).isZero();
        assertThat(gauge("insurbridge.claims.risk", "level", "HIGH")).isEqualTo(1);
        assertThat(gauge("insurbridge.claims.risk", "level", "PENDING")).isEqualTo(3);
        assertThat(registry.get("insurbridge.claims.approved.amount").gauge().value()).isEqualTo(950.5);

        // Une nouvelle déclaration est visible à la lecture suivante
        when(repository.countByStatus(ClaimStatus.SUBMITTED)).thenReturn(3L);
        assertThat(gauge("insurbridge.claims", "status", "SUBMITTED")).isEqualTo(3);
    }

    private double gauge(String name, String tag, String value) {
        return registry.get(name).tag(tag, value).gauge().value();
    }
}
