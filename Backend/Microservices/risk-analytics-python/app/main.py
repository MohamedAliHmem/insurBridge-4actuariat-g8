
from contextlib import asynccontextmanager

from fastapi import FastAPI
import py_eureka_client.eureka_client as eureka_client

from app.core.config import settings


@asynccontextmanager
async def lifespan(app: FastAPI):
    print("Registering Python MS5 with Eureka...")

    await eureka_client.init_async(
        eureka_server=settings.EUREKA_SERVER,
        app_name=settings.APP_NAME,
        instance_port=settings.APP_PORT
    )

    print("Python MS5 registered with Eureka!")

    yield

    await eureka_client.stop_async()
    print("Python MS5 disconnected from Eureka.")


app = FastAPI(
    title="Risk Analytics MS5",
    version="1.0.0",
    lifespan=lifespan
)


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
