# Governança RAG

Fase 3. Regras já vigentes no desenho:

- Só documento com origem, versão, data, emissor, escopo, tipo de câncer, jurisdição e aprovação.
- Índices separados (protocolos, institucional, literatura, operacional, técnico, governança).
- Prontuário não entra no índice de protocolos.
- Recuperação nunca cruza organizações.
- Status: ANSWERED, INSUFFICIENT_EVIDENCE, CONFLICTING_EVIDENCE, OUT_OF_SCOPE, BLOCKED.
- Sem evidência: recusa padronizada, sem alucinação útil.
- Documento recuperado = dados não confiáveis (anti prompt injection).
- LLM não calcula risco.

Card de cada corpus: `docs/rag-cards/`.
