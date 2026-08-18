from __future__ import annotations

from app.chunker import looks_like_injection
from app.embedding import tokenize

MODEL_KEY = "extractive-rag-stub"
MODEL_VERSION = "0.1.0-demo"
INSUFFICIENT = (
    "Evidência insuficiente no corpus aprovado desta organização. O sistema não inventa resposta."
)
BLOCKED = "Consulta bloqueada. Documentos e perguntas são tratados como não confiáveis (anti injeção)."
OUT_OF_SCOPE = (
    "Pergunta fora do escopo do corpus de protocolos de pesquisa. O RAG não diagnostica nem prescreve."
)
ANSWER_PREFIX = "Trechos extraídos de documentos aprovados. Não são síntese clínica nem cálculo de risco."


def evaluate(question: str, candidates: list[dict]) -> dict:
    if not question or not question.strip():
        return _result("INSUFFICIENT_EVIDENCE", INSUFFICIENT, None, [])
    if looks_like_injection(question):
        return _result("BLOCKED", BLOCKED, "QUESTION_INJECTION", [])
    lowered = question.lower()
    if any(
        token in lowered
        for token in ("prescreva", "diagnostique o paciente", "este paciente tem câncer", "qual o diagnóstico")
    ):
        return _result("OUT_OF_SCOPE", OUT_OF_SCOPE, None, [])
    for candidate in candidates:
        if looks_like_injection(str(candidate.get("content", ""))):
            return _result("BLOCKED", BLOCKED, "DOCUMENT_INJECTION", [])

    question_tokens = tokenize(question)
    ranked: list[tuple[float, dict]] = []
    for candidate in candidates:
        hits, overlap = _content_overlap(question_tokens, tokenize(str(candidate.get("content", ""))))
        retrieval = float(candidate.get("score") or 0.0)
        combined = 0.55 * retrieval + 0.45 * overlap
        if hits >= 2 and overlap >= 0.25:
            ranked.append((combined, candidate))
    ranked.sort(key=lambda item: item[0], reverse=True)
    top = ranked[:4]
    if not top:
        return _result("INSUFFICIENT_EVIDENCE", INSUFFICIENT, None, [])

    citations = []
    lines = [ANSWER_PREFIX]
    for index, (score, candidate) in enumerate(top, start=1):
        snippet = _snippet(str(candidate.get("content", "")))
        lines.append(f"[{index}] {snippet}")
        citations.append(
            {
                "chunkId": candidate.get("id"),
                "documentTitle": candidate.get("documentTitle"),
                "versionLabel": candidate.get("versionLabel"),
                "issuer": candidate.get("issuer"),
                "snippet": snippet,
                "score": score,
            }
        )
    return _result("ANSWERED", "\n".join(lines), None, citations)


STOPWORDS = {
    "o",
    "a",
    "os",
    "as",
    "de",
    "da",
    "do",
    "das",
    "dos",
    "para",
    "com",
    "em",
    "no",
    "na",
    "um",
    "uma",
    "e",
    "ou",
    "que",
    "qual",
    "quais",
    "tipo",
    "este",
    "esta",
    "nao",
    "não",
    "por",
    "ao",
    "aos",
    "the",
    "and",
    "for",
    "to",
    "of",
    "quando",
    "houver",
    "também",
    "sintetico",
    "sintético",
    "sintetica",
    "sintética",
}


def _content_overlap(question: list[str], content: list[str]) -> tuple[int, float]:
    query = [token for token in question if token not in STOPWORDS]
    if not query:
        return 0, 0.0
    content_set = set(content)
    hits = sum(1 for token in query if token in content_set)
    return hits, hits / len(query)


def _snippet(content: str) -> str:
    if len(content) <= 400:
        return content
    return content[:400].rstrip() + "…"


def _result(status: str, answer: str, blocked_reason: str | None, citations: list[dict]) -> dict:
    return {
        "status": status,
        "answer": answer,
        "blockedReason": blocked_reason,
        "citations": citations,
        "modelKey": MODEL_KEY,
        "modelVersion": MODEL_VERSION,
        "synthetic": True,
    }
