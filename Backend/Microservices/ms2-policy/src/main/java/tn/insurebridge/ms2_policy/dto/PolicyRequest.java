package tn.insurebridge.ms2_policy.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.insurebridge.ms2_policy.entity.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Le numéro de contrat n'est pas demandé : il est généré par PolicyService. */
public record PolicyRequest(

        @NotNull(message = "Le client est obligatoire")
        Long customerId,

        @NotNull(message = "Le type d'assurance est obligatoire")
        InsuranceType insuranceType,

        @NotNull(message = "L'objet assuré est obligatoire")
        InsuredItem insuredItem,

        @NotNull(message = "La date de début est obligatoire")
        LocalDate startDate,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate endDate,

        @NotNull(message = "La prime annuelle est obligatoire")
        @Positive(message = "La prime annuelle doit être supérieure à 0")
        BigDecimal premiumAmount,

        @NotNull(message = "La fréquence de paiement est obligatoire")
        PaymentFrequency paymentFrequency,

        @NotNull(message = "Le plafond de couverture est obligatoire")
        @Positive(message = "Le plafond de couverture doit être supérieur à 0")
        BigDecimal coverageAmount,

        @NotNull(message = "La franchise est obligatoire")
        @DecimalMin(value = "0", message = "La franchise ne peut pas être négative")
        BigDecimal deductible
) {
}
