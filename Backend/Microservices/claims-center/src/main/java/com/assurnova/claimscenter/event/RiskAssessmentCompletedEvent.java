package com.assurnova.claimscenter.event;

import com.assurnova.claimscenter.enums.RiskLevel;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Reçu de MS5. Seuls les champs utiles à MS3 sont lus. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiskAssessmentCompletedEvent(Long claimId, Integer riskScore, RiskLevel riskLevel) {
}
