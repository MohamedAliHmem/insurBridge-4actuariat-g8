package com.assurnova.claimscenter.service;

import com.assurnova.claimscenter.client.PolicyClient;
import com.assurnova.claimscenter.client.PolicyInfo;
import com.assurnova.claimscenter.dto.ClaimRequestDTO;
import com.assurnova.claimscenter.dto.ClaimUpdateDTO;
import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.exception.ResourceNotFoundException;
import com.assurnova.claimscenter.exception.ServiceUnavailableException;
import com.assurnova.claimscenter.repository.ClaimRepository;

import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimEventPublisher claimEventPublisher;
    private final PolicyClient policyClient;

    public ClaimService(
            ClaimRepository claimRepository,
            ClaimEventPublisher claimEventPublisher,
            PolicyClient policyClient) {
        this.claimRepository = claimRepository;
        this.claimEventPublisher = claimEventPublisher;
        this.policyClient = policyClient;
    }

    public Claim createClaim(ClaimRequestDTO request) {

        checkPolicy(request);
        checkCoverage(request.getPolicyId(), request.getIncidentDate());

        Claim claim = new Claim();
        claim.setPolicyId(request.getPolicyId());
        claim.setCustomerId(request.getCustomerId());
        claim.setClaimType(request.getClaimType());
        claim.setDescription(request.getDescription().trim());
        claim.setClaimedAmount(request.getClaimedAmount());
        claim.setIncidentDate(request.getIncidentDate());

        claim.setClaimReference(
                "CLM-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase()
        );
        claim.setSubmissionDate(LocalDateTime.now());
        claim.setStatus(ClaimStatus.SUBMITTED);

        return claimRepository.save(claim);
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sinistre introuvable : " + id));
    }

    public List<Claim> getClaimsByCustomer(Long customerId) {
        return claimRepository.findByCustomerId(customerId);
    }

    public List<Claim> getClaimsByPolicy(Long policyId) {
        return claimRepository.findByPolicyId(policyId);
    }

    public Claim updateClaim(Long id, ClaimUpdateDTO request) {

        Claim claim = getClaimById(id);
        requireSubmitted(claim, "modifié");

        // MS2 n'est rappelé que si la date change
        if (!request.getIncidentDate().equals(claim.getIncidentDate())) {
            checkCoverage(claim.getPolicyId(), request.getIncidentDate());
        }

        claim.setDescription(request.getDescription().trim());
        claim.setClaimedAmount(request.getClaimedAmount());
        claim.setIncidentDate(request.getIncidentDate());

        return claimRepository.save(claim);
    }

    public void deleteClaim(Long id) {
        Claim claim = getClaimById(id);
        requireSubmitted(claim, "supprimé");
        claimRepository.delete(claim);
    }

    /**
     * Transaction : si l'envoi de l'événement échoue (RabbitMQ arrêté), le changement
     * de statut est annulé. Un sinistre approuvé a donc toujours prévenu MS4.
     */
    @Transactional
    public Claim updateStatus(Long id, ClaimStatus newStatus) {

        Claim claim = getClaimById(id);

        if (!claim.getStatus().canMoveTo(newStatus)) {
            throw new IllegalStateException(
                    "Changement de statut interdit : " + claim.getStatus() + " vers " + newStatus + ".");
        }

        claim.setStatus(newStatus);
        Claim savedClaim = claimRepository.save(claim);

        if (newStatus == ClaimStatus.APPROVED) {
            claimEventPublisher.publishClaimApproved(savedClaim);
        }

        return savedClaim;
    }

    /** Dès que l'examen a commencé, le dossier ne change plus. */
    private void requireSubmitted(Claim claim, String action) {
        if (claim.getStatus() != ClaimStatus.SUBMITTED) {
            throw new IllegalStateException(
                    "Seul un sinistre au statut SUBMITTED peut être " + action + ".");
        }
    }

    /** Le contrat existe, appartient au client et correspond au type de sinistre. */
    private void checkPolicy(ClaimRequestDTO request) {

        PolicyInfo policy;

        try {
            policy = policyClient.getPolicy(request.getPolicyId());
        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException("Aucun contrat avec l'ID : " + request.getPolicyId());
        } catch (FeignException ex) {
            throw policyServiceUnavailable(ex);
        }

        if (!request.getCustomerId().equals(policy.customerId())) {
            throw new IllegalArgumentException("Ce contrat n'appartient pas à ce client.");
        }

        if (!request.getClaimType().name().equals(policy.insuranceType())) {
            throw new IllegalArgumentException(
                    "Le type de sinistre ne correspond pas au contrat (" + policy.insuranceType() + ").");
        }
    }

    private void checkCoverage(Long policyId, LocalDate incidentDate) {

        boolean covered;

        try {
            covered = policyClient.checkValidity(policyId, incidentDate);
        } catch (FeignException ex) {
            throw policyServiceUnavailable(ex);
        }

        if (!covered) {
            throw new IllegalArgumentException(
                    "Le contrat n'est pas actif ou ne couvre pas la date de l'incident.");
        }
    }

    private ServiceUnavailableException policyServiceUnavailable(FeignException cause) {
        return new ServiceUnavailableException(
                "Le service Contrats est temporairement indisponible.", cause);
    }
}
