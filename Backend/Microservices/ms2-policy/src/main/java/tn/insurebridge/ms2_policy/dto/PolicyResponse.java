
package tn.insurebridge.ms2_policy.dto;

import tn.insurebridge.ms2_policy.entity.InsuranceType;
import tn.insurebridge.ms2_policy.entity.PaymentFrequency;
import tn.insurebridge.ms2_policy.entity.Policy;
import tn.insurebridge.ms2_policy.entity.PolicyStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PolicyResponse(
        Long id,
        String policyNumber,
        Long customerId,
        InsuranceType insuranceType,
        InsuredItemResponse insuredItem,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal premiumAmount,
        PaymentFrequency paymentFrequency,
        BigDecimal coverageAmount,
        BigDecimal deductible,
        PolicyStatus status,
        LocalDateTime createdAt
) {

    public static PolicyResponse fromEntity(Policy policy) {

        InsuredItemResponse itemResponse = null;

        if (policy.getInsuredItem() != null) {
            itemResponse = new InsuredItemResponse(
                    policy.getInsuredItem().getDescription(),
                    policy.getInsuredItem().getReference(),
                    policy.getInsuredItem().getEstimatedValue()
            );
        }

        return new PolicyResponse(
                policy.getId(),
                policy.getPolicyNumber(),
                policy.getCustomerId(),
                policy.getInsuranceType(),
                itemResponse,
                policy.getStartDate(),
                policy.getEndDate(),
                policy.getPremiumAmount(),
                policy.getPaymentFrequency(),
                policy.getCoverageAmount(),
                policy.getDeductible(),
                policy.getStatus(),
                policy.getCreatedAt()
        );
    }
}
