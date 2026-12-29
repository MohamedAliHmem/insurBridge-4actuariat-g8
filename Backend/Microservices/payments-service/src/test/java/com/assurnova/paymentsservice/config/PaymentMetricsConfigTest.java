package com.assurnova.paymentsservice.config;

import com.assurnova.paymentsservice.enums.CompensationStatus;
import com.assurnova.paymentsservice.enums.PaymentStatus;
import com.assurnova.paymentsservice.repository.CompensationRepository;
import com.assurnova.paymentsservice.repository.PaymentRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaymentMetricsConfigTest {

    private final SimpleMeterRegistry registry = new SimpleMeterRegistry();

    @Test
    void lesPrimesSontMesureesParStatut() {
        PaymentRepository repository = mock(PaymentRepository.class);
        when(repository.totalAmount(any())).thenReturn(BigDecimal.ZERO);
        when(repository.countByStatus(PaymentStatus.PAID)).thenReturn(2L);
        when(repository.totalAmount(PaymentStatus.PAID)).thenReturn(new BigDecimal("500.50"));

        new PaymentMetricsConfig().paymentMetrics(repository).bindTo(registry);

        assertEquals(2, gauge("insurbridge.payments", "PAID"));
        assertEquals(500.5, gauge("insurbridge.payments.amount", "PAID"));
        assertEquals(0, gauge("insurbridge.payments", "OVERDUE"));
    }

    @Test
    void lesIndemnisationsSuiventLaBase() {
        CompensationRepository repository = mock(CompensationRepository.class);
        when(repository.totalAmount(any())).thenReturn(BigDecimal.ZERO);
        when(repository.countByStatus(CompensationStatus.PENDING)).thenReturn(1L);
        new PaymentMetricsConfig().compensationMetrics(repository).bindTo(registry);
        assertEquals(1, gauge("insurbridge.compensations", "PENDING"));

        // Le virement est fait : visible à la lecture suivante
        when(repository.countByStatus(CompensationStatus.PENDING)).thenReturn(0L);
        when(repository.countByStatus(CompensationStatus.PAID)).thenReturn(1L);
        when(repository.totalAmount(CompensationStatus.PAID)).thenReturn(new BigDecimal("4800"));
        assertEquals(0, gauge("insurbridge.compensations", "PENDING"));
        assertEquals(1, gauge("insurbridge.compensations", "PAID"));
        assertEquals(4800, gauge("insurbridge.compensations.amount", "PAID"));
    }

    private double gauge(String name, String status) {
        return registry.get(name).tag("status", status).gauge().value();
    }
}
