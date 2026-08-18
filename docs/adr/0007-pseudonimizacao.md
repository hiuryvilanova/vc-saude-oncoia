# ADR-0007 — Pseudonimização

- Status: Aceito
- Data: 2026-08-17

## Decisão

Identidade de pesquisa (`pseudonym`) é distinta de identificadores clínicos. No ambiente de demonstração todos os dados já nascem sintéticos. Para dados reais (Fase 6), a chave de religação fica em cofre fora do dataset analítico — desenho pendente de DPO.

## Consequências

ML recebe snapshot sem nome. Logs não carregam identificador direto.
