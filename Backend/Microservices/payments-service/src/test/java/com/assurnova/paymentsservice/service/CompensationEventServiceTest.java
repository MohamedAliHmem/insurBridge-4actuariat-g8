
package com.assurnova.paymentsservice.service;

import com.assurnova.paymentsservice.entity.Compensation;
import com.assurnova.paymentsservice.enums.CompensationStatus;
import com.assurnova.paymentsservice.exception.ResourceNotFoundException;
import com.assurnova.paymentsservice.repository.CompensationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompensationServiceTest {

    @Mock
    private CompensationRepository compensationRepository;

    @InjectMocks
    private CompensationService compensationService;

    private Compensation createCompensation(
            CompensationStatus status) {

        Compensation compensation = new Compensation();
        compensation.setId(1L);
        compensation.setStatus(status);

        return compensation;
    }

    @Test
    void shouldMovePendingToProcessing() {

        Compensation compensation =
                createCompensation(CompensationStatus.PENDING);

        when(compensationRepository.findById(1L))
                .thenReturn(Optional.of(compensation));

        when(compensationRepository.save(any(Compensation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Compensation result =
                compensationService.updateStatus(1L, "PROCESSING");

        assertEquals(CompensationStatus.PROCESSING, result.getStatus());
        verify(compensationRepository).save(compensation);
    }

    @Test
    void shouldMoveProcessingToPaid() {

        Compensation compensation =
                createCompensation(CompensationStatus.PROCESSING);

        when(compensationRepository.findById(1L))
                .thenReturn(Optional.of(compensation));

        when(compensationRepository.save(any(Compensation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Compensation result =
                compensationService.updateStatus(1L, "PAID");

        assertEquals(CompensationStatus.PAID, result.getStatus());
        assertNotNull(result.getPaymentDate());
    }

    @Test
    void shouldRejectInvalidTransition() {

        Compensation compensation =
                createCompensation(CompensationStatus.PENDING);

        when(compensationRepository.findById(1L))
                .thenReturn(Optional.of(compensation));

        assertThrows(
                IllegalStateException.class,
                () -> compensationService.updateStatus(1L, "PAID")
        );

        verify(compensationRepository, never())
                .save(any(Compensation.class));
    }

    @Test
    void shouldReturnNotFoundForUnknownId() {

        when(compensationRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> compensationService.updateStatus(999L, "PROCESSING")
        );
    }
}
