# Backup e restauração

## Local

Volumes Docker do PostgreSQL. `make reset` apaga o laboratório sintético de propósito.

## Piloto AWS (quando existir)

RDS automated backups cifrados com KMS, S3 versionado, teste de restore trimestral. Objetivo de restore e retenção: definidos pelo controlador, não inventados aqui.

Nunca restaurar dump com dados reais em notebook de desenvolvimento.
