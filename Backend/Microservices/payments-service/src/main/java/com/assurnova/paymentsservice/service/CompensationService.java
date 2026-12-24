
package com.assurnova.paymentsservice.service;

import com.assurnova.paymentsservice.entity.Compensation;
import com.assurnova.paymentsservice.enums.CompensationStatus;
import com.assurnova.paymentsservice.exception.ResourceNotFoundException;
import com.assurnova.paymentsservice.repository.CompensationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class CompensationService {

    private final CompensationRepository compensationRepository;

    public CompensationService(
            CompensationRepository compensationRepository) {
        this.compensationRepository = compensationRepository;
    }

    public List<Compensation> getAllCompensations() {
        return compensationRepository.findAll();
    }

    public Compensation getCompensationById(Long id) {
        return compensationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Indemnisation introuvable"));
    }

    @Transactional
    public Compensation updateStatus(Long id, String newStatus) {

        Compensation compensation = getCompensationById(id);

        CompensationStatus nextStatus;

        try {
            nextStatus = CompensationStatus.valueOf(
                    newStatus.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Statut invalide");
        }

        CompensationStatus currentStatus = compensation.getStatus();

        boolean validTransition =
                (currentStatus == CompensationStatus.PENDING
                        && nextStatus == CompensationStatus.PROCESSING)

                        || (currentStatus == CompensationStatus.PROCESSING
                        && (nextStatus == CompensationStatus.PAID
                        || nextStatus == CompensationStatus.FAILED))

                        || (currentStatus == CompensationStatus.FAILED
                        && nextStatus == CompensationStatus.PROCESSING);

        if (!validTransition) {
            throw new IllegalStateException(
                    "Transition de statut non autorisée");
        }

        compensation.setStatus(nextStatus);

        if (nextStatus == CompensationStatus.PAID) {
            compensation.setPaymentDate(LocalDateTime.now());
        }

        return compensationRepository.save(compensation);
    }
}
