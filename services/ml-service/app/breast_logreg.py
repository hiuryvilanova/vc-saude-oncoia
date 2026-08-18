"""Baseline logístico sintético treinado no startup. Não é modelo clínico."""

from __future__ import annotations

from typing import Any

import numpy as np
from sklearn.linear_model import LogisticRegression

from app.breast_dummy import FEATURE_SCHEMA, predict as dummy_predict

MODEL_ID = "breast-research-logreg"
MODEL_VERSION = "0.1.0-demo"

_rng = np.random.default_rng(42)
_fitted_model: LogisticRegression | None = None


def _features_vector(features: dict[str, Any]) -> np.ndarray:
    birth = features.get("birth_year")
    age = 0.0 if birth is None else (2026 - int(birth)) / 100.0
    lump = 1.0 if features.get("breast_lump") else 0.0
    family = 1.0 if features.get("family_history_breast_cancer") else 0.0
    birads = 0.0 if features.get("birads") is None else int(features["birads"]) / 6.0
    days = 0.0 if features.get("days_since_index") is None else min(1.0, int(features["days_since_index"]) / 90.0)
    sex = 1.0 if str(features.get("sex") or "").upper() == "FEMALE" else 0.0
    return np.array([age, lump, family, birads, days, sex], dtype=float)


def _train() -> LogisticRegression:
    xs = []
    ys = []
    for _ in range(400):
        birth = int(_rng.integers(1940, 1995))
        features = {
            "birth_year": birth,
            "sex": "FEMALE" if _rng.random() > 0.1 else "MALE",
            "breast_lump": bool(_rng.random() > 0.5),
            "family_history_breast_cancer": bool(_rng.random() > 0.7),
            "birads": int(_rng.integers(1, 6)),
            "days_since_index": int(_rng.integers(1, 90)),
        }
        dummy = dummy_predict(features)
        label = 1 if (dummy.get("score") or 0) >= 0.40 else 0
        if _rng.random() < 0.08:
            label = 1 - label
        xs.append(_features_vector(features))
        ys.append(label)
    model = LogisticRegression(random_state=42, max_iter=200)
    model.fit(np.vstack(xs), np.array(ys))
    return model


def _fitted() -> LogisticRegression:
    global _fitted_model
    if _fitted_model is None:
        _fitted_model = _train()
    return _fitted_model


def predict(features: dict[str, Any]) -> dict[str, Any]:
    dummy = dummy_predict(features)
    if dummy["abstained"]:
        dummy["modelId"] = MODEL_ID
        dummy["modelVersion"] = MODEL_VERSION
        dummy["featureSchemaVersion"] = FEATURE_SCHEMA
        return dummy

    proba = float(_fitted().predict_proba(_features_vector(features).reshape(1, -1))[0, 1])
    band = "HIGH" if proba >= 0.70 else "INTERMEDIATE" if proba >= 0.40 else "LOW"
    dummy["score"] = proba
    dummy["riskBand"] = band
    dummy["uncertaintyLower"] = max(0.0, proba - 0.15)
    dummy["uncertaintyUpper"] = min(1.0, proba + 0.15)
    dummy["modelId"] = MODEL_ID
    dummy["modelVersion"] = MODEL_VERSION
    dummy["factors"] = dummy.get("factors") or []
    dummy["factors"] = [
        item for item in dummy["factors"]
    ] + [
        {
            "name": "logistic_baseline_synthetic",
            "direction": "NEUTRAL",
            "importance": 0.01,
            "displayValue": "treinado em rótulos sintéticos do dummy + ruído",
        }
    ]
    return dummy
