package tn.insurebridge.ms2_policy.service;

import tn.insurebridge.ms2_policy.dto.PolicyRequest;
import tn.insurebridge.ms2_policy.entity.*;
import tn.insurebridge.ms2_policy.exception.*;
import tn.insurebridge.ms2_policy.repository.PolicyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;import tn.insurebridge.ms2_policy.client.CustomerClient;
import tn.insurebridge.ms2_policy.dto.CustomerResponse;
import feign.FeignException;import tn.insurebridge.ms2_policy.dto.PolicyResponse;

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

        // 2. Validate policy dates
        validateDates(request.startDate(), request.endDate());

        // 3. Check duplicate policy number
        if (repository.existsByPolicyNumber(request.policyNumber())) {
            throw new PolicyConflictException(
                    "Policy number already exists."
            );
        }

        // 4. Create policy
        Policy policy = new Policy();
        copyRequestToPolicy(request, policy);

        policy.setStatus(PolicyStatus.DRAFT);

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

        validateDates(request.startDate(), request.endDate());

        Policy policy = getPolicyById(id);

        if (!policy.getPolicyNumber().equals(request.policyNumber())
                && repository.existsByPolicyNumber(request.policyNumber())) {
            throw new PolicyConflictException(
                    "Policy number already exists."
            );
        }

        copyRequestToPolicy(request, policy);

        return repository.save(policy);
    }

    public Policy updateStatus(Long id, PolicyStatus newStatus) {

        Policy policy = getPolicyById(id);

        switch (newStatus) {
            case ACTIVE -> policy.activate();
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

        policy.setPolicyNumber(request.policyNumber());
        policy.setCustomerId(request.customerId());
        policy.setInsuranceType(request.insuranceType());
        policy.setInsuredItem(request.insuredItem());
        policy.setStartDate(request.startDate());
        policy.setEndDate(request.endDate());
        policy.setPremiumAmount(request.premiumAmount());
        policy.setPaymentFrequency(request.paymentFrequency());
        policy.setCoverageAmount(request.coverageAmount());
        policy.setDeductible(request.deductible());
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "The end date must be equal to or after the start date."
            );
        }
    }

    private void validateCustomer(Long customerId) {

        CustomerResponse customer;

        try {
            customer = customerClient.getCustomerById(customerId);

        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException(
                    "Customer does not exist with ID: " + customerId
            );

        } catch (FeignException ex) {
            throw new CustomerServiceUnavailableException(
                    "Customer service is temporarily unavailable."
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
                    "Cannot create a policy for an inactive customer."
            );
        }
    }
}