# ADR-0001 — Monólito modular para o núcleo transacional

- Status: Aceito
- Data: 2026-08-17

## Contexto

Há doze módulos de domínio e a tentação de iniciar com microsserviços.

## Decisão

O núcleo (`core-api`) é um monólito modular. ML, RAG e ingestão pesada são serviços separados por tecnologia e ciclo de artefato. Extração adicional exige justificativa documentada.

## Consequências

Deploys mais simples no piloto; limites de pacote precisam ser protegidos por ArchUnit; um módulo não acessa repositório JPA de outro.
