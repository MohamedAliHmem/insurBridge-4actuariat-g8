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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class ClaimService {

    private static final Logger log = LoggerFactory.getLogger(ClaimService.class);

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
        claim.setIncidentCity(request.getIncidentCity());

        claim.setClaimReference(
                "CLM-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase()
        );
        claim.setSubmissionDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        claim.setStatus(ClaimStatus.SUBMITTED);

        Claim savedClaim = claimRepository.save(claim);
        requestRiskAnalysis(savedClaim);
        return savedClaim;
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

        boolean dateChanged = !request.getIncidentDate().equals(claim.getIncidentDate());
        boolean amountChanged = request.getClaimedAmount().compareTo(claim.getClaimedAmount()) != 0;

        if (dateChanged) {
            if (request.getIncidentDate().isAfter(claim.getSubmissionDate().toLocalDate())) {
                throw new IllegalArgumentException(
                        "La date de l'incident ne peut pas suivre la date de déclaration.");
            }
            checkCoverage(claim.getPolicyId(), request.getIncidentDate());
        }

        claim.setDescription(request.getDescription().trim());
        claim.setClaimedAmount(request.getClaimedAmount());
        claim.setIncidentDate(request.getIncidentDate());
        claim.setIncidentCity(request.getIncidentCity());

        // Le score dépend de la date et du montant : il faut le recalculer
        if (dateChanged || amountChanged) {
            claim.setRiskScore(null);
            claim.setRiskLevel(null);
        }

        Claim savedClaim = claimRepository.save(claim);
        if (dateChanged || amountChanged) {
            requestRiskAnalysis(savedClaim);
        }
        return savedClaim;
    }

    public void deleteClaim(Long id) {
        Claim claim = getClaimById(id);
        requireSubmitted(claim, "supprimé");
        claimRepository.delete(claim);
    }

    /**
     * Transaction : si l'envoi de l'événement échoue (RabbitMQ arrêté), le changement
     * de statut est annulé. Un sinistre approuvé a donc toujours prévenu MS4.
     *
     * @param approvedAmount obligatoire pour APPROVED, absent sinon
     * @param username       utilisateur lu dans le jeton Keycloak
     */
    @Transactional
    public Claim updateStatus(Long id, ClaimStatus newStatus, BigDecimal approvedAmount, String username) {

        Claim claim = getClaimById(id);

        if (!claim.getStatus().canMoveTo(newStatus)) {
            throw new IllegalStateException(
                    "Changement de statut interdit : " + claim.getStatus() + " vers " + newStatus + ".");
        }

        checkApprovedAmount(claim, newStatus, approvedAmount);

        claim.setStatus(newStatus);

        if (newStatus == ClaimStatus.APPROVED || newStatus == ClaimStatus.REJECTED) {
            claim.setDecidedBy(username);
            claim.setDecisionDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        }

        if (newStatus != ClaimStatus.APPROVED) {
            return claimRepository.save(claim);
        }

        PolicyInfo policy = findPolicy(claim.getPolicyId());
        claim.setApprovedAmount(approvedAmount);
        Claim savedClaim = claimRepository.save(claim);
        claimEventPublisher.publishClaimApproved(savedClaim, policy);
        return savedClaim;
    }

    private void checkApprovedAmount(Claim claim, ClaimStatus newStatus, BigDecimal approvedAmount) {

        if (newStatus != ClaimStatus.APPROVED) {
            if (approvedAmount != null) {
                throw new IllegalArgumentException("Le montant approuvé n'est accepté que pour une approbation.");
            }
            return;
        }

        if (approvedAmount == null || approvedAmount.signum() <= 0) {
            throw new IllegalArgumentException("Le montant approuvé est obligatoire et doit être supérieur à 0.");
        }

        if (approvedAmount.compareTo(claim.getClaimedAmount()) > 0) {
            throw new IllegalArgumentException("Le montant approuvé ne peut pas dépasser le montant demandé.");
        }
    }

    /**
     * Le sinistre est déjà enregistré : une panne de RabbitMQ ne doit pas bloquer le client.
     * Le gestionnaire peut alors lancer l'analyse à la main depuis la page Risques.
     */
    private void requestRiskAnalysis(Claim claim) {
        try {
            claimEventPublisher.publishClaimSubmitted(claim);
        } catch (AmqpException ex) {
            log.error("Analyse du risque non demandée pour le sinistre {}", claim.getId(), ex);
        }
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

        PolicyInfo policy = findPolicy(request.getPolicyId());

        if (!request.getCustomerId().equals(policy.customerId())) {
            throw new IllegalArgumentException("Ce contrat n'appartient pas à ce client.");
        }

        if (!request.getClaimType().name().equals(policy.insuranceType())) {
            throw new IllegalArgumentException(
                    "Le type de sinistre ne correspond pas au contrat (" + policy.insuranceType() + ").");
        }
    }

    private PolicyInfo findPolicy(Long policyId) {
        try {
            return policyClient.getPolicy(policyId);
        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException("Aucun contrat avec l'ID : " + policyId);
        } catch (FeignException ex) {
            throw policyServiceUnavailable(ex);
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
