
from pymongo import MongoClient, ASCENDING, DESCENDING
from app.core.config import settings


client = MongoClient(
    settings.MONGODB_URL,
    serverSelectionTimeoutMS=5000
)

database = client[settings.MONGODB_DATABASE]

risk_assessments_collection = database[
    settings.MONGODB_COLLECTION
]


def connect_to_mongodb():
    client.admin.command("ping")

    risk_assessments_collection.create_index(
        [("claimId", ASCENDING)]
    )

    risk_assessments_collection.create_index(
        [("analysisDate", DESCENDING)]
    )

    risk_assessments_collection.create_index(
        [("eventId", ASCENDING)],
        unique=True
    )

    risk_assessments_collection.create_index(
        [("assessmentId", ASCENDING)],
        unique=True
    )

    print("MongoDB connected successfully!")


def close_mongodb_connection():
    client.close()
