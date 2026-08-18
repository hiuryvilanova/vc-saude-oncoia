# ADR-0004 — Estratégia de interoperabilidade

- Status: Aceito
- Data: 2026-08-17

## Decisão

Camada de integração desacoplada (worker). Contratos: FHIR R4 como perfil-alvo inicial a ser confirmado com cada parceiro, JSON e CSV no piloto. Idempotência, proveniência, DLQ e reprocessamento são obrigatórios. Nenhum parceiro de produção é ligado sem autorização.

## Pendência

Versão FHIR definitiva por instituição — registrar ADR específico quando houver acordo.
