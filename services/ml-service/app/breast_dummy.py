"""Heurística demonstrativa de mama. Não é modelo clínico."""

from __future__ import annotations

from datetime import date
from typing import Any

MODEL_ID = "breast-research-dummy"
MODEL_VERSION = "0.1.0-demo"
FEATURE_SCHEMA = "1.0.0"


def predict(features: dict[str, Any]) -> dict[str, Any]:
    missing: list[str] = []
    if features.get("birth_year") is None:
        missing.append("birth_year")
    if not features.get("sex"):
        missing.append("sex")

    tracked = [
        "birth_year",
        "sex",
        "breast_lump",
        "family_history_breast_cancer",
        "birads",
        "days_since_index",
    ]
    present = sum(1 for field in tracked if features.get(field) is not None)
    completeness = present / len(tracked)

    if missing:
        return {
            "abstained": True,
            "abstentionReason": "INSUFFICIENT_CRITICAL_FIELDS",
            "score": None,
            "delayRiskScore": None,
            "riskBand": "UNKNOWN",
            "confidence": None,
            "uncertaintyLower": None,
            "uncertaintyUpper": None,
            "completeness": completeness,
            "criticalFieldsMissing": missing,
            "outOfDistribution": False,
            "factors": [],
            "modelId": MODEL_ID,
            "modelVersion": MODEL_VERSION,
            "featureSchemaVersion": FEATURE_SCHEMA,
            "synthetic": True,
        }

    birth_year = int(features["birth_year"])
    age = date.today().year - birth_year
    lump = bool(features.get("breast_lump"))
    family = bool(features.get("family_history_breast_cancer"))
    birads = None if features.get("birads") is None else int(features["birads"])
    days = None if features.get("days_since_index") is None else int(features["days_since_index"])

    score = 0.10
    if age >= 50:
        score += 0.15
    if age >= 70:
        score += 0.10
    if lump:
        score += 0.25
    if family:
        score += 0.15
    if birads is not None and birads >= 4:
        score += 0.30
    if birads is not None and birads >= 5:
        score += 0.15
    score = max(0.0, min(1.0, score))

    delay = 0.15
    if days is not None and days > 60:
        delay = 0.70
    elif days is not None and days > 30:
        delay = 0.40

    ood = age < 18 or age > 100 or (birads is not None and (birads < 0 or birads > 6))
    band = "HIGH" if score >= 0.70 else "INTERMEDIATE" if score >= 0.40 else "LOW"
    confidence = max(0.35, completeness - (0.20 if ood else 0.0))

    factors: list[dict[str, Any]] = [
        {
            "name": "age_group",
            "direction": "INCREASES" if age >= 50 else "DECREASES",
            "importance": 0.21 if age >= 50 else 0.05,
            "displayValue": f"{age} anos",
        }
    ]
    if lump:
        factors.append(
            {"name": "breast_lump", "direction": "INCREASES", "importance": 0.25, "displayValue": "presente"}
        )
    if family:
        factors.append(
            {
                "name": "family_history_breast_cancer",
                "direction": "INCREASES",
                "importance": 0.15,
                "displayValue": "presente",
            }
        )
    if birads is not None:
        factors.append(
            {
                "name": "birads",
                "direction": "INCREASES" if birads >= 4 else "NEUTRAL",
                "importance": 0.30 if birads >= 4 else 0.04,
                "displayValue": str(birads),
            }
        )

    return {
        "abstained": False,
        "abstentionReason": None,
        "score": score,
        "delayRiskScore": delay,
        "riskBand": band,
        "confidence": confidence,
        "uncertaintyLower": max(0.0, score - 0.12),
        "uncertaintyUpper": min(1.0, score + 0.12),
        "completeness": completeness,
        "criticalFieldsMissing": missing,
        "outOfDistribution": ood,
        "factors": factors,
        "modelId": MODEL_ID,
        "modelVersion": MODEL_VERSION,
        "featureSchemaVersion": FEATURE_SCHEMA,
        "synthetic": True,
    }
