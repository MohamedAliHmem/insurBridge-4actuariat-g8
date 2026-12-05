
from datetime import datetime, timezone

from pydantic import BaseModel, Field

from app.models.risk_assessment import RiskLevel


class RiskAssessmentDocument(BaseModel):
    assessmentId: str
    eventId: str

    claimId: int
    customerId: int
    policyId: int

    riskScore: int = Field(ge=0, le=100)
    riskLevel: RiskLevel

    analysisDate: datetime = Field(
        default_factory=lambda: datetime.now(timezone.utc)
    )

    factorsSummary: list[str]

