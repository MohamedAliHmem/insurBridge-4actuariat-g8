
from datetime import datetime
from enum import Enum

from pydantic import BaseModel, Field


class RiskLevel(str, Enum):
    LOW = "LOW"
    MEDIUM = "MEDIUM"
    HIGH = "HIGH"


class RiskAssessmentCompleted(BaseModel):
    eventId: str
    occurredAt: datetime

    claimId: int
    assessmentId: str

    riskScore: int = Field(ge=0, le=100)
    riskLevel: RiskLevel

    analysisDate: datetime
    factorsSummary: list[str]
