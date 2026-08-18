# Runbook operacional local

| Sintoma | Ação |
|---|---|
| API 401 | Keycloak no ar? Realm `oncoia` importado? Clock skew? |
| API 403 | Papel do usuário e organização selecionada |
| Avaliação ABSTAINED | Campos críticos (ano de nascimento, sexo) ausentes — esperado |
| ML timeout | `ml-service` saudável em `:8090`; circuit breaker abre e a avaliação falha de forma explícita, sem score inventado |
| Postgres recusa | `POSTGRES_PASSWORD` do `.env` vs volume antigo: `make reset` |
| Banner some | Regressão: não mesclar; teste de UI |
| Contêiner parou | `restart: unless-stopped` deve subir de novo; se o host dormiu, ligue o PC e `docker compose up -d` |
| Precisa 24h/7 de verdade | Não é este Compose. Ver [AVAILABILITY.md](AVAILABILITY.md) |

Logs: `make logs`. Sem colar laudos ou nomes reais em chamado.
