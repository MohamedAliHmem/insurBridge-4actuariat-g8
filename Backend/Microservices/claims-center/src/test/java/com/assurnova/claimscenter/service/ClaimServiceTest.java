package com.assurnova.claimscenter.service;

import com.assurnova.claimscenter.client.PolicyClient;
import com.assurnova.claimscenter.client.PolicyInfo;
import com.assurnova.claimscenter.dto.ClaimRequestDTO;
import com.assurnova.claimscenter.dto.ClaimUpdateDTO;
import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.enums.ClaimType;
import com.assurnova.claimscenter.exception.ResourceNotFoundException;
import com.assurnova.claimscenter.exception.ServiceUnavailableException;
import com.assurnova.claimscenter.repository.ClaimRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    private static final LocalDate INCIDENT = LocalDate.of(2026, 12, 10);

    @Mock
    private ClaimRepository repository;
    @Mock
    private ClaimEventPublisher publisher;
    @Mock
    private PolicyClient policyClient;
    @InjectMocks
    private ClaimService service;

    // ---------- Création ----------

    @Test
    void createsSubmittedClaimWhenPolicyIsValid() {
        when(policyClient.getPolicy(1L)).thenReturn(new PolicyInfo(1L, 4L, "AUTO"));
        when(policyClient.checkValidity(1L, INCIDENT)).thenReturn(true);
        when(repository.save(any(Claim.class))).thenAnswer(call -> call.getArgument(0));

        Claim claim = service.createClaim(request());

        assertEquals(ClaimStatus.SUBMITTED, claim.getStatus());
        assertTrue(claim.getClaimReference().startsWith("CLM-"));
        assertNotNull(claim.getSubmissionDate());
        assertEquals(4L, claim.getCustomerId());
    }

    @Test
    void rejectsUnknownPolicy() {
        when(policyClient.getPolicy(1L)).thenThrow(mock(FeignException.NotFound.class));
        assertRejected(IllegalArgumentException.class);
    }

    @Test
    void rejectsPolicyOfAnotherCustomer() {
        when(policyClient.getPolicy(1L)).thenReturn(new PolicyInfo(1L, 99L, "AUTO"));
        assertRejected(IllegalArgumentException.class);
    }

    @Test
    void rejectsTypeDifferentFromPolicy() {
        when(policyClient.getPolicy(1L)).thenReturn(new PolicyInfo(1L, 4L, "HOME"));
        assertRejected(IllegalArgumentException.class);
    }

    @Test
    void rejectsDateNotCovered() {
        when(policyClient.getPolicy(1L)).thenReturn(new PolicyInfo(1L, 4L, "AUTO"));
        when(policyClient.checkValidity(1L, INCIDENT)).thenReturn(false);
        assertRejected(IllegalArgumentException.class);
    }

    @Test
    void reportsPolicyServiceDown() {
        when(policyClient.getPolicy(1L)).thenThrow(mock(FeignException.ServiceUnavailable.class));
        assertRejected(ServiceUnavailableException.class);
    }

    // ---------- Modification et suppression ----------

    @Test
    void updatesSubmittedClaimWithoutCallingPolicyWhenDateIsUnchanged() {
        Claim claim = existing(ClaimStatus.SUBMITTED);
        when(repository.save(claim)).thenReturn(claim);

        service.updateClaim(10L, update(INCIDENT));

        assertEquals("Nouvelle description", claim.getDescription());
        assertEquals(new BigDecimal("900"), claim.getClaimedAmount());
        verifyNoInteractions(policyClient);
    }

    @Test
    void rejectsUpdateWhenNewDateIsNotCovered() {
        existing(ClaimStatus.SUBMITTED);
        LocalDate other = INCIDENT.minusYears(5);
        when(policyClient.checkValidity(1L, other)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> service.updateClaim(10L, update(other)));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = ClaimStatus.class, names = "SUBMITTED", mode = EnumSource.Mode.EXCLUDE)
    void refusesToUpdateOrDeleteOnceReviewStarted(ClaimStatus status) {
        existing(status);

        assertThrows(IllegalStateException.class, () -> service.updateClaim(10L, update(INCIDENT)));
        assertThrows(IllegalStateException.class, () -> service.deleteClaim(10L));
        verify(repository, never()).save(any());
        verify(repository, never()).delete(any());
    }

    @Test
    void deletesSubmittedClaim() {
        Claim claim = existing(ClaimStatus.SUBMITTED);
        service.deleteClaim(10L);
        verify(repository).delete(claim);
    }

    @Test
    void reportsUnknownClaim() {
        when(repository.findById(77L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deleteClaim(77L));
    }

    // ---------- Statuts ----------

    @ParameterizedTest
    @CsvSource({
            "SUBMITTED, UNDER_REVIEW", "UNDER_REVIEW, APPROVED", "UNDER_REVIEW, REJECTED",
            "APPROVED, CLOSED", "REJECTED, CLOSED"
    })
    void allowsNormalWorkflow(ClaimStatus from, ClaimStatus to) {
        Claim claim = existing(from);
        when(repository.save(claim)).thenReturn(claim);

        assertEquals(to, service.updateStatus(10L, to).getStatus());

        // MS4 n'est prévenu que pour une approbation
        verify(publisher, times(to == ClaimStatus.APPROVED ? 1 : 0)).publishClaimApproved(claim);
    }

    @ParameterizedTest
    @CsvSource({
            "SUBMITTED, SUBMITTED", "SUBMITTED, APPROVED", "SUBMITTED, REJECTED", "SUBMITTED, CLOSED",
            "UNDER_REVIEW, SUBMITTED", "UNDER_REVIEW, CLOSED", "APPROVED, APPROVED", "APPROVED, REJECTED",
            "REJECTED, APPROVED", "CLOSED, APPROVED", "CLOSED, SUBMITTED"
    })
    void refusesOtherTransitions(ClaimStatus from, ClaimStatus to) {
        Claim claim = existing(from);

        assertThrows(IllegalStateException.class, () -> service.updateStatus(10L, to));

        assertEquals(from, claim.getStatus());
        verify(repository, never()).save(any());
        verifyNoInteractions(publisher);
    }

    // ---------- Données de test ----------

    private void assertRejected(Class<? extends RuntimeException> expected) {
        assertThrows(expected, () -> service.createClaim(request()));
        verify(repository, never()).save(any());
    }

    private Claim existing(ClaimStatus status) {
        Claim claim = new Claim();
        claim.setId(10L);
        claim.setPolicyId(1L);
        claim.setCustomerId(4L);
        claim.setIncidentDate(INCIDENT);
        claim.setStatus(status);
        when(repository.findById(10L)).thenReturn(Optional.of(claim));
        return claim;
    }

    private ClaimRequestDTO request() {
        ClaimRequestDTO dto = new ClaimRequestDTO();
        dto.setPolicyId(1L);
        dto.setCustomerId(4L);
        dto.setClaimType(ClaimType.AUTO);
        dto.setDescription("Accident sur un parking");
        dto.setClaimedAmount(new BigDecimal("800"));
        dto.setIncidentDate(INCIDENT);
        return dto;
    }

    private ClaimUpdateDTO update(LocalDate date) {
        ClaimUpdateDTO dto = new ClaimUpdateDTO();
        dto.setDescription("Nouvelle description");
        dto.setClaimedAmount(new BigDecimal("900"));
        dto.setIncidentDate(date);
        return dto;
    }
}
