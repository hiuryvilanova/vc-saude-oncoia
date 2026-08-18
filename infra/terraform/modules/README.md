# Terraform — piloto AWS

Flags caras desligadas por padrão (`enable_pilot`, `enable_multi_az`, `enable_opensearch`, `enable_sagemaker`).

Não aplicar sem conta de pesquisa, orçamento e revisão. Ver ADR-0009 e ADR-0014.

| Módulo | Intenção |
|---|---|
| `vpc` | VPC + subnets públicas/privadas |
| `data` | RDS PostgreSQL 16 e Redis |
| `object-storage` | S3 para documentos de conhecimento |
| `ecs` | Serviços Fargate do Compose |

Enquanto `enable_pilot=false`, o ambiente `dev` só emite avisos e não cria recurso.
