
package com.assurnova.claimscenter.service;

import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.exception.ResourceNotFoundException;
import com.assurnova.claimscenter.repository.ClaimRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimEventPublisher claimEventPublisher;

    public ClaimService(
            ClaimRepository claimRepository,
            ClaimEventPublisher claimEventPublisher) {
        this.claimRepository = claimRepository;
        this.claimEventPublisher = claimEventPublisher;
    }

    public Claim createClaim(Claim claim) {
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
                        new ResourceNotFoundException(
                                "Claim not found with id: " + id
                        ));
    }

    public List<Claim> getClaimsByCustomer(Long customerId) {
        return claimRepository.findByCustomerId(customerId);
    }

    public List<Claim> getClaimsByPolicy(Long policyId) {
        return claimRepository.findByPolicyId(policyId);
    }

    public Claim updateStatus(Long id, String newStatus) {

        Claim claim = getClaimById(id);

        ClaimStatus previousStatus = claim.getStatus();
        ClaimStatus status;

        try {
            status = ClaimStatus.valueOf(newStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid status: " + newStatus
            );
        }

        claim.setStatus(status);

        Claim savedClaim = claimRepository.save(claim);

        // Envoyer un événement uniquement lors du passage à APPROVED
        if (previousStatus != ClaimStatus.APPROVED
                && status == ClaimStatus.APPROVED) {

            claimEventPublisher.publishClaimApproved(savedClaim);
        }

        return savedClaim;
    }
}
