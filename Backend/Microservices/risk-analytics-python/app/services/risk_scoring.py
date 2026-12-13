
from dataclasses import dataclass
from datetime import date
from decimal import Decimal

from app.models.claim_event import ClaimSubmitted
from app.models.risk_assessment import RiskLevel


# PROVISIONAL SETTINGS — to be validated by the project group.
AMOUNT_WEIGHT = 60
DECLARATION_DELAY_WEIGHT = 40

# Provisional thresholds, assuming the amount is expressed in TND.
LOW_AMOUNT_LIMIT = Decimal("1000")
MEDIUM_AMOUNT_LIMIT = Decimal("5000")

# Declaration delay thresholds, in calendar days.
LOW_DELAY_LIMIT = 2
MEDIUM_DELAY_LIMIT = 7


@dataclass
class RiskScoringResult:
    risk_score: int
    risk_level: RiskLevel
    factors_summary: list[str]


def calculate_amount_score(amount: Decimal) -> int:
    """Return a provisional score based on the estimated claim amount."""

    if amount < 0:
        raise ValueError("Estimated amount cannot be negative.")

    if amount < LOW_AMOUNT_LIMIT:
        return 0

    if amount < MEDIUM_AMOUNT_LIMIT:
        return 50

    return 100


def calculate_delay_score(
        incident_date: date,
        declaration_date: date
) -> int:
    """Return a provisional score based on declaration delay."""

    delay_days = (declaration_date - incident_date).days

    if delay_days < 0:
        raise ValueError(
            "Declaration date cannot be before the incident date."
        )

    if delay_days <= LOW_DELAY_LIMIT:
        return 0

    if delay_days <= MEDIUM_DELAY_LIMIT:
        return 50

    return 100


def classify_risk(score: int) -> RiskLevel:
    """Classify the final score using the project's proposed thresholds."""

    if score <= 39:
        return RiskLevel.LOW

    if score <= 69:
        return RiskLevel.MEDIUM

    return RiskLevel.HIGH


def calculate_risk(claim: ClaimSubmitted) -> RiskScoringResult:
    """Calculate a preliminary risk assessment from the available event data."""

    amount_score = calculate_amount_score(claim.estimatedAmount)

    delay_score = calculate_delay_score(
        claim.incidentDate,
        claim.declarationDate.date()
    )

    weighted_score = (
                             amount_score * AMOUNT_WEIGHT
                             + delay_score * DECLARATION_DELAY_WEIGHT
                     ) / 100

    final_score = round(weighted_score)
    risk_level = classify_risk(final_score)

    factors_summary = [
        f"AMOUNT_SCORE_{amount_score}",
        f"DECLARATION_DELAY_SCORE_{delay_score}",
        "POLICY_AGE_NOT_AVAILABLE",
        "SUPPORTING_DOCUMENTS_NOT_AVAILABLE",
        "CLAIM_HISTORY_NOT_AVAILABLE",
        "PRELIMINARY_SCORE_USING_AVAILABLE_FACTORS_ONLY"
    ]

    return RiskScoringResult(
        risk_score=final_score,
        risk_level=risk_level,
        factors_summary=factors_summary
    )
