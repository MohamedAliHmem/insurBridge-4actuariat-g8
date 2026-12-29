package com.insurbridge.customercenter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.List;

/** Appels vers MS3 Claims. */
@FeignClient(name = "claims-center")
public interface ClaimClient {

    @GetMapping("/api/claims/customer/{customerId}")
    List<ClaimView> findByCustomer(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/claims")
    ClaimView create(@RequestBody NewClaim claim);

    record ClaimView(
            Long id,
            String claimReference,
            Long policyId,
            Long customerId,
            String claimType,
            String description,
            BigDecimal claimedAmount,
            String incidentDate,
            String submissionDate,
            String status
    ) {
    }

    /** Corps attendu par MS3 (ClaimRequestDTO). */
    record NewClaim(
            Long policyId,
            Long customerId,
            String claimType,
            String description,
            BigDecimal claimedAmount,
            String incidentDate
    ) {
    }
}
