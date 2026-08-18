# ADR-0005 — DICOMweb

- Status: Aceito (preparação)
- Data: 2026-08-17

## Decisão

Imagens não entram no PostgreSQL. No futuro: DICOMweb (QIDO-RS, WADO-RS, STOW-RS) contra PACS parceiro; metadados no núcleo; pixels em object storage. Fora da Fase 2.

## Consequências

Evita blob relacional; exige gateway e acordo institucional antes da Fase 5 avançada.
