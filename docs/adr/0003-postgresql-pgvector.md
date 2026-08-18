# ADR-0003 — PostgreSQL 16 e pgvector

- Status: Aceito
- Data: 2026-08-17

## Decisão

Um PostgreSQL 16 com extensão `vector` no piloto. OLTP, outbox, auditoria e embeddings (Fase 3) convivem no mesmo servidor, em schemas separados quando o RAG entrar.

## Consequências

Operação local simples; RDS compatível; se o RAG crescer, o índice vetorial pode migrar sem mudar o domínio.
