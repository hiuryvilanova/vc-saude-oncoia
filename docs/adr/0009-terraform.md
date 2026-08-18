# ADR-0009 — Terraform e piloto sem Kubernetes

- Status: Aceito
- Data: 2026-08-17

## Decisão

IaC em Terraform. Piloto em ECS Fargate. Kubernetes somente com ADR novo e justificativa. Módulos reutilizáveis; recursos caros atrás de flags (`multi_az`, `opensearch`, `sagemaker`, `llm_provider`).

## Consequências

`terraform apply` inicial deve permanecer barato; budgets e alertas fazem parte do módulo de conta.
