# ADR-0015 — Política de uso de LLM

- Status: Aceito
- Data: 2026-08-17

## Decisão

LLM só entra no RAG, sobre documentos aprovados, com citações, recusa e defesa contra prompt injection. Proibido: calcular risco, preencher snapshot, decidir prioridade, treinar com o texto gerado. Provedor (Bedrock ou outro) atrás de porta. Sem envio de PII a provedor não autorizado. Sem internet aberta como fonte clínica.

## Consequências

Fase 2 não depende de chave de LLM. Fase 3 pode usar modelo local stub até haver contrato.
