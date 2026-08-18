# ADR-0002 — Separação entre ML e RAG

- Status: Aceito
- Data: 2026-08-17

## Decisão

Inferência de risco e recuperação de evidências são processos, contratos, índices e auditorias distintos. O RAG nunca alimenta o modelo. O LLM nunca calcula risco.

## Consequências

Dois runtimes Python; o `core-api` orquestra; falha do RAG não impede avaliação dummy; falha do ML não inventa evidência.
