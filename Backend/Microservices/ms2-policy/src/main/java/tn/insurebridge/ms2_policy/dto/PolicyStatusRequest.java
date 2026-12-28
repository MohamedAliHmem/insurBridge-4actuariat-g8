package tn.insurebridge.ms2_policy.dto;

import jakarta.validation.constraints.NotNull;
import tn.insurebridge.ms2_policy.entity.PolicyStatus;

public record PolicyStatusRequest(
        @NotNull(message = "Le statut est obligatoire")
        PolicyStatus status
) {
}