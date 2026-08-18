# ADR-0013 — Governança de modelos

- Status: Aceito
- Data: 2026-08-17

## Decisão

Todo artefato em produção de inferência tem `model_id`, versão, desfecho, dataset, responsável e status (registered/active/inactive). Rollback é troca de versão ativa, não retrino silencioso. Decisões humanas não treinam o modelo automaticamente. O dummy `0.1.0-demo` nunca é descrito como modelo clínico validado.

## Consequências

UI mostra versão e aviso. Métricas clínicas só aparecem com avaliação real (Fase 4+).
