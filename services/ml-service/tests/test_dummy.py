from fastapi.testclient import TestClient

from app.breast_dummy import predict
from app.main import app


def test_abstention() -> None:
    result = predict({})
    assert result["abstained"] is True
    assert "birth_year" in result["criticalFieldsMissing"]
    assert result["score"] is None


def test_deterministic_high() -> None:
    features = {
        "birth_year": 1968,
        "sex": "FEMALE",
        "breast_lump": True,
        "family_history_breast_cancer": True,
        "birads": 4,
        "days_since_index": 10,
    }
    first = predict(features)
    second = predict(features)
    assert first["score"] == second["score"]
    assert first["abstained"] is False
    assert first["modelVersion"] == "0.1.0-demo"


def test_http_prediction_accepts_camel_case_body() -> None:
    client = TestClient(app)
    response = client.post(
        "/v1/predictions",
        json={
            "cancerType": "BREAST",
            "features": {"birth_year": 1968, "sex": "FEMALE"},
            "synthetic": True,
        },
    )
    assert response.status_code == 200
    assert "abstained" in response.json()


def test_logreg_is_labeled_and_not_clinical() -> None:
    from app.breast_logreg import MODEL_ID, predict as logreg_predict

    result = logreg_predict(
        {
            "birth_year": 1950,
            "sex": "FEMALE",
            "breast_lump": True,
            "family_history_breast_cancer": True,
            "birads": 5,
            "days_since_index": 10,
        }
    )
    assert result["modelId"] == MODEL_ID
    assert result["abstained"] is False
    assert 0.0 <= result["score"] <= 1.0
