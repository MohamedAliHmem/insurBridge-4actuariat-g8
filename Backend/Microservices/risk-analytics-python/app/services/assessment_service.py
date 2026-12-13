
from uuid import uuid4

from app.database.mongodb import risk_assessments_collection
from app.models.claim_event import ClaimSubmitted
from app.models.risk_assessment import RiskAssessmentCompleted
from app.models.risk_assessment_document import RiskAssessmentDocument
from app.services.risk_scoring import calculate_risk


def save_assessment(assessment: RiskAssessmentDocument) -> bool:
    document = assessment.model_dump(mode="python")

    result = risk_assessments_collection.update_one(
        {"eventId": assessment.eventId},
        {"$setOnInsert": document},
        upsert=True
    )

    return result.upserted_id is not None


def create_assessment(
        claim: ClaimSubmitted
) -> tuple[RiskAssessmentDocument, bool]:
    """
    Calculate and persist a risk assessment for a submitted claim.

    Returns:
        The saved assessment and whether it was newly inserted.
    """

    # 1. Calculate the risk
    scoring_result = calculate_risk(claim)

    # 2. Build the MongoDB document
    assessment = RiskAssessmentDocument(
        assessmentId=str(uuid4()),
        eventId=claim.eventId,
        claimId=claim.claimId,
        customerId=claim.customerId,
        policyId=claim.policyId,
        riskScore=scoring_result.risk_score,
        riskLevel=scoring_result.risk_level,
        factorsSummary=scoring_result.factors_summary
    )

    # 3. Save it (idempotently)
    inserted = save_assessment(assessment)

    # 4. If this event was already processed, return its existing assessment
    if not inserted:
        existing = risk_assessments_collection.find_one(
            {"eventId": claim.eventId}
        )

        if existing is not None:
            existing.pop("_id", None)
            assessment = RiskAssessmentDocument.model_validate(existing)

    return assessment, inserted


def build_assessment_event(
        claim: ClaimSubmitted,
        assessment: RiskAssessmentDocument
) -> RiskAssessmentCompleted:
    """Build the event that MS5 will publish to RabbitMQ."""

    return RiskAssessmentCompleted(
        eventId=claim.eventId,
        occurredAt=assessment.analysisDate,
        claimId=assessment.claimId,
        assessmentId=assessment.assessmentId,
        riskScore=assessment.riskScore,
        riskLevel=assessment.riskLevel,
        analysisDate=assessment.analysisDate,
        factorsSummary=assessment.factorsSummary
    )
