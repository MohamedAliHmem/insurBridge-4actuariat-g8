package tn.insurebridge.ms2_policy.dto;

import tn.insurebridge.ms2_policy.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRequest(
        String policyNumber,
        Long customerId,
        InsuranceType insuranceType,
        InsuredItem insuredItem,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal premiumAmount,
        PaymentFrequency paymentFrequency,
        BigDecimal coverageAmount,
        BigDecimal deductible
) {
}