package com.assurnova.claimscenter.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Envoyé à MS5, qui calcule le risque. Les noms des champs sont ceux attendus par MS5. */
public record ClaimSubmittedEvent(
        String eventId,
        LocalDateTime occurredAt,
        Long claimId,
        Long customerId,
        Long policyId,
        LocalDateTime declarationDate,
        LocalDate incidentDate,
        String incidentCity,
        String description,
        BigDecimal estimatedAmount,
        String currency
) {
}
