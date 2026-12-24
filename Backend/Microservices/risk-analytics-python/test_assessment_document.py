
from app.models.risk_assessment_document import RiskAssessmentDocument

assessment = RiskAssessmentDocument(
    assessmentId="risk-test-001",
    eventId="evt-claim-test-001",
    claimId=1001,
    customerId=25,
    policyId=310,
    riskScore=42,
    riskLevel="MEDIUM",
    factorsSummary=[
        "DOCUMENTS_PRESENT",
        "AMOUNT_MEDIUM",
        "POLICY_OLDER_THAN_6_MONTHS"
    ]
)

print(assessment.model_dump(mode="json"))
print("\nRiskAssessmentDocument model works!")
