"""Teste l'API sans MongoDB ni RabbitMQ : une base en mémoire les remplace."""

import mongomock
import pytest
from fastapi import FastAPI
from fastapi.testclient import TestClient

from app.api import risk_routes
from app.services import assessment_service


@pytest.fixture
def client(monkeypatch):
    collection = mongomock.MongoClient().db.risk_assessments
    published = []

    async def fake_publish(event):
        published.append(event)

    monkeypatch.setattr(risk_routes, "risk_assessments_collection", collection)
    monkeypatch.setattr(assessment_service, "risk_assessments_collection", collection)
    monkeypatch.setattr(risk_routes, "publish_risk_assessment", fake_publish)

    app = FastAPI()
    app.include_router(risk_routes.router)
    test_client = TestClient(app)
    test_client.published = published
    return test_client


def body(claim_id=1, amount=6000, incident="2026-11-01"):
    return {
        "claimId": claim_id, "customerId": 1, "policyId": 1,
        "declarationDate": "2026-11-10T10:00:00", "incidentDate": incident,
        "estimatedAmount": amount
    }


def test_analysis_is_created_once(client):
    first = client.post("/api/risk-assessments", json=body())
    second = client.post("/api/risk-assessments", json=body(amount=10))

    assert first.status_code == 201
    assert first.json()["riskLevel"] == "HIGH"
    assert second.status_code == 200
    assert second.json()["assessmentId"] == first.json()["assessmentId"]
    assert len(client.published) == 1


def test_read_endpoints(client):
    high = client.post("/api/risk-assessments", json=body()).json()
    client.post("/api/risk-assessments", json=body(2, 500, "2026-11-10"))

    assert len(client.get("/api/risk-assessments").json()) == 2
    assert len(client.get("/api/risk-assessments?level=LOW").json()) == 1
    assert [a["claimId"] for a in client.get("/api/risk-assessments/high-risk").json()] == [1]
    assert client.get("/api/risk-assessments/claim/2").json()["riskLevel"] == "LOW"
    by_id = client.get(f"/api/risk-assessments/{high['assessmentId']}").json()
    assert by_id["claimId"] == 1
    assert by_id["analysisDate"].endswith("Z")


def test_errors(client):
    assert client.get("/api/risk-assessments/claim/99").status_code == 404
    assert client.get("/api/risk-assessments/unknown").status_code == 404
    assert client.post("/api/risk-assessments", json=body(incident="2026-12-01")).status_code == 400
    assert client.post("/api/risk-assessments", json=body(amount=-5)).status_code == 422
