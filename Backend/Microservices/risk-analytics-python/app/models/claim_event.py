
from datetime import date, datetime
from decimal import Decimal

from pydantic import BaseModel, Field


class ClaimSubmitted(BaseModel):
    eventId: str
    occurredAt: datetime

    claimId: int
    customerId: int
    policyId: int

    declarationDate: datetime
    incidentDate: date
    incidentCity: str
    description: str

    estimatedAmount: Decimal = Field(ge=0)
    currency: str
