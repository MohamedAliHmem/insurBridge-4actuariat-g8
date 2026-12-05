
from app.database.mongodb import risk_assessments_collection
from app.models.risk_assessment_document import RiskAssessmentDocument


def save_assessment(assessment: RiskAssessmentDocument) -> bool:
    document = assessment.model_dump(mode="python")

    result = risk_assessments_collection.update_one(
        {"eventId": assessment.eventId},
        {"$setOnInsert": document},
        upsert=True
    )

    return result.upserted_id is not None
