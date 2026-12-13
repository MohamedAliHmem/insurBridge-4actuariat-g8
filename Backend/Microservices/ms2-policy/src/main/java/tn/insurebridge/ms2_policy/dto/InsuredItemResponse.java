package tn.insurebridge.ms2_policy.dto;

import java.math.BigDecimal;

public record InsuredItemResponse(
        String description,
        String reference,
        BigDecimal estimatedValue
) {
}
