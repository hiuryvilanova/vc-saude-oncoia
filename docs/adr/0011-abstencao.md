# ADR-0011 — Abstenção

- Status: Aceito
- Data: 2026-08-17

## Decisão

O sistema deve recusar estimar quando campos críticos faltam, quando o caso está fora da distribuição conhecida, ou quando o módulo declara baixa confiança operacional. Abstenção é estado de primeira classe (`ABSTAINED`), visível na UI, auditada, e encaminha revisão humana. Não se completa score com imputação oculta nesta fase.

## Consequências

Política de prioridade trata abstenção como `MANUAL_REVIEW`. Métrica de taxa de abstenção será real, nunca inventada.
