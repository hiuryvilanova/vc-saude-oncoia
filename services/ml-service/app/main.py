from fastapi import FastAPI
from pydantic import BaseModel, Field

from app.breast_dummy import MODEL_ID as DUMMY_ID, MODEL_VERSION as DUMMY_VERSION, predict as dummy_predict
from app.breast_logreg import MODEL_ID as LOGREG_ID, predict as logreg_predict

app = FastAPI(
    title="VC Saúde OncoIA ML Service",
    description="Inferência demonstrativa. Não calcula diagnóstico. Não usa LLM.",
    version=DUMMY_VERSION,
)


class PredictionRequest(BaseModel):
    cancer_type: str = Field(alias="cancerType", default="BREAST")
    features: dict
    synthetic: bool = True
    model_key: str = Field(alias="modelKey", default=DUMMY_ID)

    model_config = {"populate_by_name": True}


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok", "model": DUMMY_ID, "version": DUMMY_VERSION, "logreg": LOGREG_ID}


@app.post("/v1/predictions")
def create_prediction(body: PredictionRequest) -> dict:
    if body.cancer_type != "BREAST":
        return {
            "abstained": True,
            "abstentionReason": "UNSUPPORTED_CANCER_TYPE",
            "criticalFieldsMissing": [],
            "completeness": 0,
            "outOfDistribution": False,
            "factors": [],
            "modelId": body.model_key,
            "modelVersion": DUMMY_VERSION,
            "synthetic": True,
        }
    if body.model_key == LOGREG_ID:
        return logreg_predict(body.features)
    return dummy_predict(body.features)
