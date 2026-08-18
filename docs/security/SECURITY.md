# Segurança da informação — operação

Complementa [SECURITY.md](../../SECURITY.md) e o [modelo de ameaças](THREAT-MODEL.md).

## Autenticação

- OIDC Authorization Code com PKCE no cliente público Angular.
- Resource server JWT no `core-api`.
- Sessões curtas no IdP; refresh rotacionado.
- MFA: realm preparado; obrigatoriedade é pendência operacional da Fase 1 avançada.
- Bloqueio progressivo e auditoria de falhas ficam no Keycloak + `security_event`.

## Autorização

Papéis: `SYSTEM_ADMIN`, `ORGANIZATION_ADMIN`, `CLINICAL_REVIEWER`, `RESEARCHER`, `REGULATION_ANALYST`, `DATA_STEWARD`, `KNOWLEDGE_CURATOR`, `MODEL_ADMIN`, `AUDITOR`.

Matriz mínima da Fase 2:

| Recurso | Reviewer | Regulação | Org admin | Auditor | Researcher |
|---|---|---|---|---|---|
| Participante / timeline | RW | R | R | R | R |
| Avaliação / revisão | RW | R | — | R | R |
| Fila de pesquisa | R | RW | R | R | R |
| Auditoria | — | — | — | R | — |
| Organizações | — | — | RW da própria | R | — |

`SYSTEM_ADMIN` não usa break-glass silencioso: ações globais são auditadas.

## Proteção de dados

- TLS na borda.
- Criptografia em repouso no RDS/KMS (piloto).
- Pseudonimização no desenho de domínio.
- RLS no PostgreSQL.
- Backups: ver [BACKUP-RESTORE.md](../runbooks/BACKUP-RESTORE.md).

## Headers

- `X-Correlation-Id`
- `Idempotency-Key` em POST de avaliação, revisão e criação de participante
- `X-Organization-Id` somente após seleção validada (não substitui o contexto de sessão)
