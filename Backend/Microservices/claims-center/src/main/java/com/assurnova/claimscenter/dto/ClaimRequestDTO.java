package com.assurnova.claimscenter.dto;

import com.assurnova.claimscenter.enums.ClaimType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class ClaimRequestDTO {

    @NotNull(message = "Le contrat est obligatoire")
    @Schema(example = "1")
    private Long policyId;

    @NotNull(message = "Le client est obligatoire")
    @Schema(example = "1")
    private Long customerId;

    @NotNull(message = "Le type de sinistre est obligatoire")
    @Schema(example = "AUTO")
    private ClaimType claimType;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    @Schema(example = "Pare-chocs abîmé sur un parking à Tunis")
    private String description;

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être supérieur à 0")
    @Schema(example = "800")
    private BigDecimal claimedAmount;

    @NotNull(message = "La date de l'incident est obligatoire")
    @PastOrPresent(message = "La date de l'incident ne peut pas être dans le futur")
    @Schema(example = "2026-12-20")
    private LocalDate incidentDate;

    // Facultatif
    @Size(max = 80, message = "La ville ne doit pas dépasser 80 caractères")
    @Schema(example = "Tunis")
    private String incidentCity;
}
