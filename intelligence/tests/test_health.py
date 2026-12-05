import pytest
from fastapi.testclient import TestClient
from main import app, INTERNAL_API_SECRET

client = TestClient(app)

def test_public_health_endpoint():
    """Verify public health probe returns 200 and UP status."""
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "UP"
    assert data["service"] == "nexjob-intelligence"

def test_internal_health_endpoint_without_secret():
    """Verify internal route rejects requests without X-Internal-Secret."""
    response = client.get("/internal/health")
    assert response.status_code == 403
    assert response.json()["error"] == "FORBIDDEN"

def test_internal_health_endpoint_with_secret():
    """Verify internal route returns 200 when authenticated with X-Internal-Secret (ADR-011)."""
    headers = {"X-Internal-Secret": INTERNAL_API_SECRET}
    response = client.get("/internal/health", headers=headers)
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "UP"
    assert data["authenticated"] is True
    assert "capabilities" in data
