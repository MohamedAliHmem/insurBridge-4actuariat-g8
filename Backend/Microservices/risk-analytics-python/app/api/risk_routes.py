"""API REST de MS5, appelée par le front à travers la Gateway."""

from datetime import date, datetime, timezone
from decimal import Decimal

from fastapi import APIRouter, HTTPException, Response, status
from pydantic import BaseModel, Field

from app.database.mongodb import risk_assessments_collection
from app.messaging.publisher import publish_risk_assessment
from app.models.claim_event import ClaimSubmitted
from app.models.risk_assessment import RiskLevel
from app.models.risk_assessment_document import RiskAssessmentDocument
from app.services.assessment_service import build_assessment_event, create_assessment


router = APIRouter(prefix="/api/risk-assessments", tags=["Risk assessments"])


class ManualAssessmentRequest(BaseModel):
    """Données du sinistre à analyser manuellement."""

    claimId: int = Field(gt=0)
    customerId: int = Field(gt=0)
    policyId: int = Field(gt=0)
    declarationDate: datetime
    incidentDate: date
    incidentCity: str = ""
    description: str = ""
    estimatedAmount: Decimal = Field(ge=0)
    currency: str = "TND"


def to_assessment(document: dict) -> RiskAssessmentDocument:
    """MongoDB enlève le fuseau horaire : on précise que la date est en UTC."""
    analysis_date = document["analysisDate"]
    if analysis_date.tzinfo is None:
        document["analysisDate"] = analysis_date.replace(tzinfo=timezone.utc)
    return RiskAssessmentDocument.model_validate(document)


def find_many(criteria: dict) -> list[RiskAssessmentDocument]:
    cursor = risk_assessments_collection.find(criteria).sort("analysisDate", -1)
    return [to_assessment(document) for document in cursor]


def find_one(criteria: dict) -> RiskAssessmentDocument | None:
    document = risk_assessments_collection.find_one(
        criteria, sort=[("analysisDate", -1)]
    )
    return to_assessment(document) if document else None


@router.get("")
def list_assessments(level: RiskLevel | None = None) -> list[RiskAssessmentDocument]:
    return find_many({"riskLevel": level.value} if level else {})


@router.get("/high-risk")
def list_high_risk() -> list[RiskAssessmentDocument]:
    return find_many({"riskLevel": RiskLevel.HIGH.value})


@router.get("/claim/{claim_id}")
def get_by_claim(claim_id: int) -> RiskAssessmentDocument:
    assessment = find_one({"claimId": claim_id})
    if assessment is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Aucune analyse pour ce sinistre.")
    return assessment


@router.get("/{assessment_id}")
def get_by_id(assessment_id: str) -> RiskAssessmentDocument:
    assessment = find_one({"assessmentId": assessment_id})
    if assessment is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Analyse introuvable.")
    return assessment


@router.post("", status_code=status.HTTP_201_CREATED)
async def analyse_claim(
        request: ManualAssessmentRequest,
        response: Response
) -> RiskAssessmentDocument:
    """Un sinistre n'est analysé qu'une fois : s'il l'est déjà, on renvoie l'analyse existante."""

    existing = find_one({"claimId": request.claimId})
    if existing is not None:
        response.status_code = status.HTTP_200_OK
        return existing

    claim = ClaimSubmitted(
        eventId=f"manual-claim-{request.claimId}",
        occurredAt=datetime.now(timezone.utc),
        **request.model_dump()
    )

    try:
        assessment, _ = create_assessment(claim)
    except ValueError:
        raise HTTPException(
            status.HTTP_400_BAD_REQUEST,
            "La date de déclaration ne peut pas précéder la date de l'incident."
        )

    # Même événement que pour une analyse automatique. L'analyse est déjà
    # enregistrée : une panne de RabbitMQ ne doit pas la faire échouer.
    try:
        await publish_risk_assessment(build_assessment_event(claim, assessment))
    except Exception as exc:
        print(f"RiskAssessmentCompleted not published: {exc}")

    return assessment
