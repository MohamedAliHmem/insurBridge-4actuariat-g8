package com.assurnova.claimscenter.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Envoyé à MS4, qui calcule l'indemnisation. Voir RABBITMQ-MS3-MS4-CONTRACT.md. */
public record ClaimApprovedEvent(
        String eventId,
        Long claimId,
        Long policyId,
        Long customerId,
        BigDecimal approvedAmount,
        BigDecimal deductible,
        BigDecimal coverageAmount,
        LocalDateTime approvalDate
) {
}
