from fastapi import FastAPI
from pydantic import BaseModel, Field

app = FastAPI(
    title="VC Saúde OncoIA Ingestion Worker",
    description="Validação de payload sintético. Persistência ocorre na Core API. Sem DICOM no relacional.",
    version="0.1.0-demo",
)


class ValidateRequest(BaseModel):
    format: str = Field(pattern="^(CSV|JSON|FHIR)$")
    payload: str


@app.get("/health")
def health() -> dict[str, object]:
    return {"status": "ok", "persists": False, "dicomRelational": False}


@app.post("/v1/validate")
def validate(body: ValidateRequest) -> dict[str, object]:
    if not body.payload.strip():
        return {"valid": False, "code": "EMPTY_PAYLOAD"}
    if body.format == "CSV" and "displayName" not in body.payload and "," not in body.payload:
        return {"valid": False, "code": "CSV_SHAPE"}
    return {
        "valid": True,
        "message": "Validação local apenas. Envie o payload a POST /api/v1/imports da Core API.",
        "synthetic": True,
    }
