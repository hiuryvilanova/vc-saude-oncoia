# ADR-0014 — Estratégia AWS

- Status: Aceito
- Data: 2026-08-17

## Decisão

Conta isolada de pesquisa. VPC com sub-redes privadas para ECS e RDS. ALB + WAF + CloudFront na borda. S3 para objetos, SQS para jobs, KMS e Secrets Manager. Sem RDS público. Sem Kubernetes no piloto.

## Consequências

Custo previsível; identidade institucional (IAM Identity Center) a integrar quando houver conta real. Terraform permanece desligado até existir conta.
