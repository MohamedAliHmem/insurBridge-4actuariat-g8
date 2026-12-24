package com.insurbridge.customercenter.dto;

import com.insurbridge.customercenter.entity.CustomerStatus;
import jakarta.validation.constraints.NotNull;

/** Corps de PATCH /api/customers/{id}/status : {"status": "ACTIVE"} ou {"status": "INACTIVE"} */
public record CustomerStatusRequest(
        @NotNull(message = "Le statut est obligatoire")
        CustomerStatus status
) {
}