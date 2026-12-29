package com.assurnova.claimscenter.dto;

import com.assurnova.claimscenter.enums.ClaimType;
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
    private Long policyId;

    @NotNull(message = "Le client est obligatoire")
    private Long customerId;

    @NotNull(message = "Le type de sinistre est obligatoire")
    private ClaimType claimType;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être supérieur à 0")
    private BigDecimal claimedAmount;

    @NotNull(message = "La date de l'incident est obligatoire")
    @PastOrPresent(message = "La date de l'incident ne peut pas être dans le futur")
    private LocalDate incidentDate;

    // Facultatif
    @Size(max = 80, message = "La ville ne doit pas dépasser 80 caractères")
    private String incidentCity;
}
