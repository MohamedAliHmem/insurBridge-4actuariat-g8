
package com.assurnova.paymentsservice.service;

import com.assurnova.paymentsservice.dto.ClaimApprovedEvent;
import com.assurnova.paymentsservice.entity.Compensation;
import com.assurnova.paymentsservice.enums.CompensationStatus;
import com.assurnova.paymentsservice.repository.CompensationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CompensationEventService {

    private final CompensationRepository compensationRepository;

    public CompensationEventService(
            CompensationRepository compensationRepository) {
        this.compensationRepository = compensationRepository;
    }

    @Transactional
    public Compensation processClaimApproved(
            ClaimApprovedEvent event) {

        if (event == null ||
                event.getEventId() == null ||
                event.getEventId().isBlank()) {
            throw new IllegalArgumentException(
                    "Identifiant de l'événement obligatoire");
        }

        if (event.getClaimId() == null ||
                event.getPolicyId() == null ||
                event.getCustomerId() == null ||
                event.getApprovedAmount() == null ||
                event.getDeductible() == null ||
                event.getCoverageAmount() == null) {
            throw new IllegalArgumentException(
                    "Données de l'événement incomplètes");
        }

        if (event.getApprovedAmount().signum() < 0 ||
                event.getDeductible().signum() < 0 ||
                event.getCoverageAmount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Montants de l'événement invalides");
        }

        // Vérifier si l'événement a déjà été traité
        var existingEvent = compensationRepository
                .findBySourceEventId(event.getEventId());

        if (existingEvent.isPresent()) {
            return existingEvent.get();
        }

        // Vérifier si une indemnisation existe déjà pour ce sinistre
        var existingClaim = compensationRepository
                .findByClaimId(event.getClaimId());

        if (existingClaim.isPresent()) {
            return existingClaim.get();
        }

        Compensation compensation = new Compensation();

        compensation.setSourceEventId(event.getEventId());
        compensation.setClaimId(event.getClaimId());
        compensation.setPolicyId(event.getPolicyId());
        compensation.setCustomerId(event.getCustomerId());

        compensation.setApprovedAmount(event.getApprovedAmount());
        compensation.setDeductible(event.getDeductible());
        compensation.setCoverageAmount(event.getCoverageAmount());

        compensation.setAmount(
                compensation.calculateAmount());

        compensation.setApprovalDate(
                event.getApprovalDate() != null
                        ? event.getApprovalDate()
                        : LocalDateTime.now());

        compensation.setPaymentDate(null);
        compensation.setStatus(CompensationStatus.PENDING);

        return compensationRepository.save(compensation);
    }
}
