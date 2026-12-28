
from contextlib import asynccontextmanager

from fastapi import FastAPI
import py_eureka_client.eureka_client as eureka_client

from app.api.risk_routes import router as risk_router
from app.core.config import settings
from app.database.mongodb import (
    connect_to_mongodb,
    close_mongodb_connection
)
from app.messaging.rabbitmq import (
    connect_to_rabbitmq,
    close_rabbitmq_connection
)
from app.messaging.consumer import start_claim_consumer


@asynccontextmanager
async def lifespan(app: FastAPI):
    print("Starting Risk Analytics MS5...")

    connect_to_mongodb()
    print("MongoDB initialized.")

    await connect_to_rabbitmq()

    await start_claim_consumer()

    print("Registering Python MS5 with Eureka...")

    await eureka_client.init_async(
        eureka_server=settings.EUREKA_SERVER,
        app_name=settings.APP_NAME,
        instance_port=settings.APP_PORT
    )

    print("Python MS5 registered with Eureka!")

    try:
        yield
    finally:
        await eureka_client.stop_async()
        await close_rabbitmq_connection()
        close_mongodb_connection()

        print("Risk Analytics MS5 stopped.")


app = FastAPI(
    title="Risk Analytics MS5",
    version="1.0.0",
    lifespan=lifespan
)

app.include_router(risk_router)


@app.get("/")
def home():
    return {
        "service": "Risk Analytics MS5",
        "implementation": "Python",
        "status": "running"
    }


@app.get("/health")
def health():
    return {"status": "UP"}
