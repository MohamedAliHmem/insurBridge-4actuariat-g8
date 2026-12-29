package com.insurbridge.customercenter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.List;

/** Appels vers MS2 Policy. L'adresse vient d'Eureka, grâce au nom du service. */
@FeignClient(name = "ms2-policy")
public interface PolicyClient {

    @GetMapping("/api/policies/customer/{customerId}")
    List<PolicyView> findByCustomer(@PathVariable("customerId") Long customerId);

    /** Seulement les champs utiles à l'espace client. Dates au format AAAA-MM-JJ. */
    record PolicyView(
            Long id,
            String policyNumber,
            Long customerId,
            String insuranceType,
            InsuredItemView insuredItem,
            String startDate,
            String endDate,
            BigDecimal premiumAmount,
            String paymentFrequency,
            BigDecimal coverageAmount,
            BigDecimal deductible,
            String status
    ) {
    }

    record InsuredItemView(String description, String reference) {
    }
}
