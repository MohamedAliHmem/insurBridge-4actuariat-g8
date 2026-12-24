
from app.database.mongodb import (
    connect_to_mongodb,
    close_mongodb_connection,
    risk_assessments_collection
)

from app.models.risk_assessment_document import RiskAssessmentDocument
from app.services.assessment_service import save_assessment


assessment = RiskAssessmentDocument(
    assessmentId="risk-test-002",
    eventId="evt-claim-test-002",
    claimId=1002,
    customerId=25,
    policyId=310,
    riskScore=42,
    riskLevel="MEDIUM",
    factorsSummary=[
        "DOCUMENTS_PRESENT",
        "AMOUNT_MEDIUM"
    ]
)

try:
    connect_to_mongodb()

    first_save = save_assessment(assessment)
    second_save = save_assessment(assessment)

    print("First save:", first_save)
    print("Second save:", second_save)

    saved_document = risk_assessments_collection.find_one(
        {"eventId": "evt-claim-test-002"}
    )

    print("Document found:", saved_document is not None)

finally:
    risk_assessments_collection.delete_one(
        {"eventId": "evt-claim-test-002"}
    )
    close_mongodb_connection()
