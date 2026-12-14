
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    APP_NAME: str = "risk-analytics-center"
    APP_PORT: int = 8086

    MONGODB_URL: str = "mongodb://127.0.0.1:27017"
    MONGODB_DATABASE: str = "risk_db"
    MONGODB_COLLECTION: str = "risk_assessments"

    RABBITMQ_URL: str = "amqp://guest:guest@localhost:5672/"
    RABBITMQ_INCOMING_QUEUE: str = "claim.submitted"
    RABBITMQ_OUTGOING_QUEUE: str = "risk.assessment.completed"

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore"
    )

    EUREKA_SERVER: str = "http://localhost:8761/eureka"

settings = Settings()
