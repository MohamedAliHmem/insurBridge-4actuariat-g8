
from datetime import date, datetime, timezone
from decimal import Decimal

import pytest

from app.models.claim_event import ClaimSubmitted
from app.models.risk_assessment import RiskLevel
from app.services.risk_scoring import calculate_risk


def make_claim(
        amount: str,
        incident_date: date,
        declaration_date: datetime
) -> ClaimSubmitted:
    return ClaimSubmitted(
        eventId="evt-test-001",
        occurredAt=datetime(2026, 11, 9, 10, 30, tzinfo=timezone.utc),
        claimId=1001,
        customerId=25,
        policyId=310,
        declarationDate=declaration_date,
        incidentDate=incident_date,
        incidentCity="Tunis",
        description="Accident automobile",
        estimatedAmount=Decimal(amount),
        currency="TND"
    )


def test_low_risk_assessment():
    claim = make_claim(
        amount="500",
        incident_date=date(2026, 11, 8),
        declaration_date=datetime(2026, 11, 9, 10, 30, tzinfo=timezone.utc)
    )

    result = calculate_risk(claim)

    assert result.risk_score == 0
    assert result.risk_level == RiskLevel.LOW


def test_medium_risk_assessment():
    claim = make_claim(
        amount="2500",
        incident_date=date(2026, 11, 1),
        declaration_date=datetime(2026, 11, 6, 10, 30, tzinfo=timezone.utc)
    )

    result = calculate_risk(claim)

    assert result.risk_score == 50
    assert result.risk_level == RiskLevel.MEDIUM


def test_high_risk_assessment():
    claim = make_claim(
        amount="6000",
        incident_date=date(2026, 11, 1),
        declaration_date=datetime(2026, 11, 10, 10, 30, tzinfo=timezone.utc)
    )

    result = calculate_risk(claim)

    assert result.risk_score == 100
    assert result.risk_level == RiskLevel.HIGH


def test_missing_factors_are_reported():
    claim = make_claim(
        amount="2500",
        incident_date=date(2026, 11, 8),
        declaration_date=datetime(2026, 11, 9, 10, 30, tzinfo=timezone.utc)
    )

    result = calculate_risk(claim)

    assert "POLICY_AGE_NOT_AVAILABLE" in result.factors_summary
    assert "SUPPORTING_DOCUMENTS_NOT_AVAILABLE" in result.factors_summary
    assert "CLAIM_HISTORY_NOT_AVAILABLE" in result.factors_summary


def test_declaration_before_incident_is_rejected():
    claim = make_claim(
        amount="2500",
        incident_date=date(2026, 11, 9),
        declaration_date=datetime(2026, 11, 8, 10, 30, tzinfo=timezone.utc)
    )

    with pytest.raises(ValueError):
        calculate_risk(claim)
