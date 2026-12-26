package com.assurnova.paymentsservice.service;

import com.assurnova.paymentsservice.dto.ClaimApprovedEvent;
import com.assurnova.paymentsservice.entity.Compensation;
import com.assurnova.paymentsservice.enums.CompensationStatus;
import com.assurnova.paymentsservice.repository.CompensationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimApprovedEventContractTest {

    @Mock
    private CompensationRepository compensationRepository;

    @InjectMocks
    private CompensationEventService compensationEventService;

    private ClaimApprovedEvent event(String eventId, Long claimId,
                                     String approved, String deductible,
                                     String coverage) {
        return new ClaimApprovedEvent(eventId, claimId, 1L, 4L,
                new BigDecimal(approved), new BigDecimal(deductible),
                new BigDecimal(coverage), LocalDateTime.of(2026, 12, 25, 10, 0));
    }

    @Test
    void shouldCalculateCompensationFromRealEventAmounts() {
        when(compensationRepository.findBySourceEventId("evt-test-1"))
                .thenReturn(Optional.empty());
        when(compensationRepository.findByClaimId(10L)).thenReturn(Optional.empty());
        when(compensationRepository.save(any(Compensation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Compensation result = compensationEventService.processClaimApproved(
                event("evt-test-1", 10L, "800.00", "100.00", "700.00"));

        assertEquals(new BigDecimal("800.00"), result.getApprovedAmount());
        assertEquals(new BigDecimal("100.00"), result.getDeductible());
        assertEquals(new BigDecimal("700.00"), result.getCoverageAmount());
        assertEquals(new BigDecimal("700.00"), result.getAmount());
        assertEquals(CompensationStatus.PENDING, result.getStatus());
        assertNull(result.getPaymentDate());
        verify(compensationRepository).save(any(Compensation.class));
    }

    @Test
    void shouldNeverProduceNegativeCompensationWhenDeductibleExceedsApproval() {
        when(compensationRepository.findBySourceEventId("evt-test-2"))
                .thenReturn(Optional.empty());
        when(compensationRepository.findByClaimId(11L)).thenReturn(Optional.empty());
        when(compensationRepository.save(any(Compensation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Compensation result = compensationEventService.processClaimApproved(
                event("evt-test-2", 11L, "80.00", "100.00", "500.00"));

        assertEquals(0, result.getAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    void shouldNotCreateDuplicateCompensationForSameEvent() {
        Compensation existing = new Compensation();
        existing.setSourceEventId("evt-existing");
        when(compensationRepository.findBySourceEventId("evt-existing"))
                .thenReturn(Optional.of(existing));

        Compensation result = compensationEventService.processClaimApproved(
                event("evt-existing", 12L, "800.00", "100.00", "700.00"));

        assertSame(existing, result);
        verify(compensationRepository, never()).save(any(Compensation.class));
    }

    @Test
    void shouldRejectMissingFinancialAmounts() {
        ClaimApprovedEvent invalid = event("evt-invalid", 13L, "800.00", "100.00", "700.00");
        invalid.setApprovedAmount(null);
        assertThrows(IllegalArgumentException.class,
                () -> compensationEventService.processClaimApproved(invalid));
        verifyNoInteractions(compensationRepository);
    }
}
