# Serviço de RAG

Motor extrativo de demonstração. Recupera trechos de documentos **já aprovados** e **não calcula risco**.

- Embeddings: hash determinístico 64-d (`hash-embed-demo`), sem baixar modelo grande.
- Sem evidência: recusa (`INSUFFICIENT_EVIDENCE`), sem alucinar.
- Documento recuperado = conteúdo não confiável (anti prompt injection).
- LLM não calcula risco clínico.
