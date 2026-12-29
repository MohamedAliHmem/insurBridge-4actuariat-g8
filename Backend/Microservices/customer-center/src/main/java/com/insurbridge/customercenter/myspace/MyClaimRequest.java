package com.insurbridge.customercenter.myspace;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Sinistre déclaré par le client. Il n'envoie jamais son customerId : il vient de son jeton. */
public record MyClaimRequest(

        @NotNull(message = "Le contrat est obligatoire")
        @Schema(example = "1")
        Long policyId,

        @NotNull(message = "La date de l'incident est obligatoire")
        @PastOrPresent(message = "La date de l'incident ne peut pas être dans le futur")
        @Schema(example = "2026-12-10")
        LocalDate incidentDate,

        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être supérieur à 0")
        @Schema(example = "500")
        BigDecimal claimedAmount,

        @NotNull(message = "La description est obligatoire")
        @Size(min = 10, max = 1000, message = "La description doit contenir entre 10 et 1000 caractères")
        @Schema(example = "Rétroviseur arraché sur un parking à Sousse")
        String description
) {
}
