# Implantação

## Local

```bash
cp .env.example .env
docker compose up --build
```

## CI

Workflow em `.github/workflows/ci.yml`: formata/linta o que estiver disponível, testa `core-api` e `ml-service`, não publica segredos.

## Piloto AWS

Terraform em `infra/terraform/environments/dev` com flags caras desligadas. Deploy ECS somente após imagem assinada (pipeline P2). Aprovação manual antes de homologação/produção.

Este software não está autorizado para produção assistencial.
