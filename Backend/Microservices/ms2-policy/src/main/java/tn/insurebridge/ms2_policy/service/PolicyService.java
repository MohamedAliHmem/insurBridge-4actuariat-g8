package tn.insurebridge.ms2_policy.service;

import tn.insurebridge.ms2_policy.dto.PolicyRequest;
import tn.insurebridge.ms2_policy.entity.*;
import tn.insurebridge.ms2_policy.exception.*;
import tn.insurebridge.ms2_policy.repository.PolicyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.insurebridge.ms2_policy.client.CustomerClient;
import tn.insurebridge.ms2_policy.dto.CustomerResponse;
import feign.FeignException;
import tn.insurebridge.ms2_policy.dto.PolicyResponse;

@Service
@Transactional
public class PolicyService {

    private final PolicyRepository repository;
    private final CustomerClient customerClient;

    public PolicyService(
            PolicyRepository repository,
            CustomerClient customerClient) {

        this.repository = repository;
        this.customerClient = customerClient;
    }

    public Policy createPolicy(PolicyRequest request) {

        // 1. Verify customer through MS1
        validateCustomer(request.customerId());

        // 2. Validate dates, amounts and insured item
        validateRequest(request);
        if (request.endDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Impossible de créer un contrat déjà terminé."
            );
        }

        // 3. Create policy
        Policy policy = new Policy();
        copyRequestToPolicy(request, policy);
        policy.setCustomerId(request.customerId());
        policy.setStatus(PolicyStatus.DRAFT);

        // 4. Le numéro envoyé par le front est ignoré : il est toujours recalculé ici
        policy.setPolicyNumber(generatePolicyNumber(request.insuranceType()));

        // 5. Save policy
        return repository.save(policy);
    }

    @Transactional(readOnly = true)
    public List<Policy> getAllPolicies() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Policy getPolicyById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new PolicyNotFoundException(
                                "Policy not found with ID: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public PolicyResponse getPolicyResponseById(Long id) {

        Policy policy = getPolicyById(id);

        return PolicyResponse.fromEntity(policy);
    }

    @Transactional(readOnly = true)
    public List<Policy> getPoliciesByCustomer(Long customerId) {
        return repository.findByCustomerId(customerId);
    }

    public Policy updatePolicy(Long id, PolicyRequest request) {

        validateRequest(request);

        Policy policy = getPolicyById(id);

        if (policy.getStatus() == PolicyStatus.EXPIRED
                || policy.getStatus() == PolicyStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Un contrat expiré ou annulé ne peut plus être modifié."
            );
        }

        // Le numéro et le client d'un contrat ne changent jamais
        copyRequestToPolicy(request, policy);

        return repository.save(policy);
    }

    public Policy updateStatus(Long id, PolicyStatus newStatus) {

        Policy policy = getPolicyById(id);

        switch (newStatus) {
            case ACTIVE -> {
                if (policy.getEndDate().isBefore(LocalDate.now())) {
                    throw new IllegalStateException(
                            "Impossible d'activer un contrat dont la date de fin est dépassée."
                    );
                }
                policy.activate();
            }
            case SUSPENDED -> policy.suspend();
            case CANCELLED -> policy.cancel();
            case EXPIRED -> {
                if (policy.getStatus() != PolicyStatus.ACTIVE
                        && policy.getStatus() != PolicyStatus.SUSPENDED) {
                    throw new IllegalStateException(
                            "This policy cannot be expired."
                    );
                }
                policy.setStatus(PolicyStatus.EXPIRED);
            }
            default -> throw new IllegalArgumentException(
                    "Invalid status transition."
            );
        }

        return repository.save(policy);
    }

    @Transactional(readOnly = true)
    public boolean checkValidity(Long id, LocalDate date) {
        return getPolicyById(id).isValidAt(date);
    }

    private void copyRequestToPolicy(
            PolicyRequest request, Policy policy) {

        policy.setInsuranceType(request.insuranceType());
        policy.setInsuredItem(request.insuredItem());
        policy.setStartDate(request.startDate());
        policy.setEndDate(request.endDate());
        policy.setPremiumAmount(request.premiumAmount());
        policy.setPaymentFrequency(request.paymentFrequency());
        policy.setCoverageAmount(request.coverageAmount());
        policy.setDeductible(request.deductible());
    }

    /** Numéro que recevrait un contrat créé maintenant : affiché dans le formulaire. */
    @Transactional(readOnly = true)
    public String getNextPolicyNumber(InsuranceType type) {
        return generatePolicyNumber(type);
    }

    /**
     * Exemple : AUTO-2026-00012 (type, année, puis plus grand numéro existant + 1).
     * La contrainte UNIQUE de la base reste la garantie finale : si deux agents
     * enregistrent au même instant, le second reçoit une erreur 409 et réessaie.
     */
    private String generatePolicyNumber(InsuranceType type) {
        String prefix = type + "-" + LocalDate.now().getYear() + "-";

        long last = repository.findByPolicyNumberStartingWith(prefix)
                .stream()
                .map(policy -> policy.getPolicyNumber().substring(prefix.length()))
                .filter(suffix -> suffix.matches("\\d{1,9}"))
                .mapToLong(Long::parseLong)
                .max()
                .orElse(0);

        return prefix + "%05d".formatted(last + 1);
    }

    /** Règles qui comparent plusieurs champs entre eux. */
    private void validateRequest(PolicyRequest request) {

        if (!request.endDate().isAfter(request.startDate())) {
            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure à la date de début."
            );
        }

        if (request.deductible().compareTo(request.coverageAmount()) >= 0) {
            throw new IllegalArgumentException(
                    "La franchise doit être inférieure au plafond de couverture."
            );
        }

        if (request.premiumAmount().compareTo(request.coverageAmount()) >= 0) {
            throw new IllegalArgumentException(
                    "La prime annuelle doit être inférieure au plafond de couverture."
            );
        }

        InsuredItem item = request.insuredItem();
        InsuranceType type = request.insuranceType();
        BigDecimal value = item.getEstimatedValue();

        if (isBlank(item.getDescription())) {
            throw new IllegalArgumentException(
                    "La description de l'objet assuré est obligatoire."
            );
        }

        if (type == InsuranceType.AUTO && isBlank(item.getReference())) {
            throw new IllegalArgumentException(
                    "L'immatriculation est obligatoire pour une assurance auto."
            );
        }

        boolean valueRequired = type == InsuranceType.AUTO || type == InsuranceType.HOME;
        if ((valueRequired && value == null) || (value != null && value.signum() <= 0)) {
            throw new IllegalArgumentException(
                    "La valeur estimée de l'objet doit être supérieure à 0."
            );
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private void validateCustomer(Long customerId) {

        CustomerResponse customer;

        try {
            customer = customerClient.getCustomerById(customerId);

        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException(
                    "Aucun client avec l'ID : " + customerId
            );

        } catch (FeignException ex) {
            throw new CustomerServiceUnavailableException(
                    "Le service Clients est temporairement indisponible."
            );
        }

        if (customer == null || customer.id() == null
                || !customer.id().equals(customerId)) {
            throw new IllegalArgumentException(
                    "Invalid customer information returned by Customer service."
            );
        }

        if (!"ACTIVE".equalsIgnoreCase(customer.status())) {
            throw new IllegalArgumentException(
                    "Impossible de créer un contrat pour un client inactif."
            );
        }
    }
}