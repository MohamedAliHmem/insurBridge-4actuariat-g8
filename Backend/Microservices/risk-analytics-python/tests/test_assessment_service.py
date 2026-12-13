
from datetime import date, datetime, timezone, timedelta
from decimal import Decimal

from app.models.claim_event import ClaimSubmitted
from app.services.assessment_service import create_assessment
from app.database.mongodb import risk_assessments_collection


def test_create_assessment_in_mongodb():
    now = datetime.now(timezone.utc)
    event_id = "evt-integration-test-001"

    # Clean up data from previous test runs
    risk_assessments_collection.delete_one({"eventId": event_id})

    claim = ClaimSubmitted(
        eventId=event_id,
        occurredAt=now,
        claimId=9001,
        customerId=25,
        policyId=310,
        declarationDate=now,
        incidentDate=(now - timedelta(days=2)).date(),
        incidentCity="Tunis",
        description="Test accident",
        estimatedAmount=Decimal("2500"),
        currency="TND"
    )

    try:
        assessment, inserted = create_assessment(claim)

        assert inserted is True
        assert assessment.claimId == 9001
        assert 0 <= assessment.riskScore <= 100

        repeated_assessment, inserted_again = create_assessment(claim)

        assert inserted_again is False
        assert repeated_assessment.assessmentId == assessment.assessmentId

    finally:
        risk_assessments_collection.delete_one({"eventId": event_id})
