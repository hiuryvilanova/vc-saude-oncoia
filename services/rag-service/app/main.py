from fastapi import FastAPI
from pydantic import BaseModel, Field

from app.engine import MODEL_KEY, MODEL_VERSION, evaluate

app = FastAPI(
    title="VC Saúde OncoIA RAG Service",
    description="Recuperação extrativa de demonstração. Não calcula risco. Sem síntese clínica.",
    version=MODEL_VERSION,
)


class Candidate(BaseModel):
    id: str
    content: str
    document_title: str = Field(alias="documentTitle")
    version_label: str = Field(alias="versionLabel")
    issuer: str
    score: float = 0.0

    model_config = {"populate_by_name": True}


class QueryRequest(BaseModel):
    question: str
    candidates: list[Candidate] = Field(default_factory=list)
    synthetic: bool = True


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok", "model": MODEL_KEY, "version": MODEL_VERSION}


@app.post("/v1/query")
def query(body: QueryRequest) -> dict:
    payload = [
        {
            "id": item.id,
            "content": item.content,
            "documentTitle": item.document_title,
            "versionLabel": item.version_label,
            "issuer": item.issuer,
            "score": item.score,
        }
        for item in body.candidates
    ]
    return evaluate(body.question, payload)
