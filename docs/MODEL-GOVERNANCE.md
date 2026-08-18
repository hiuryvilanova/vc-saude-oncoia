# Governança de modelos

Complementa ADR-0013.

## Registro mínimo

`model_id`, versão, tipo de câncer, desfecho, horizonte, dataset, responsável, status, model card.

## Fase 2

Único artefato ativo: `breast-research-dummy` versão `0.1.0-demo`.

Texto obrigatório:

> Modelo demonstrativo executado com dados sintéticos. Nenhuma conclusão clínica pode ser obtida a partir deste resultado.

Não publicar AUROC, AUPRC ou calibração inventados.

## Fase 4

Artefatos demonstrativos:

- `breast-research-dummy` `0.1.0-demo` (padrão da avaliação)
- `breast-research-logreg` `0.1.0-demo` (opcional, treinado no startup com dados sintéticos)

Consulta: `GET /api/v1/models`. UI: tela Modelos.

Não publicar AUROC, AUPRC ou calibração inventados.
