from fastapi.testclient import TestClient

from app.main import app


def test_health_and_empty_payload() -> None:
    client = TestClient(app)
    assert client.get("/health").json()["dicomRelational"] is False
    rejected = client.post("/v1/validate", json={"format": "CSV", "payload": "   "})
    assert rejected.json()["valid"] is False
