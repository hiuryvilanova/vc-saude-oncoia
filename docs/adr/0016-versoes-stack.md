# ADR-0016 — Versões da stack

- Status: Aceito
- Data: 2026-08-17

## Contexto

Em 17/08/2026: Spring Boot 3.5 encerrou OSS em 30/06/2026; 4.1.0 é a linha estável vigente. Angular 22 é a release ativa; 19 está em EOL.

## Decisão

| Componente | Versão |
|---|---|
| Java | 21 LTS |
| Spring Boot | 4.1.0 |
| Angular | 22.1.x |
| TypeScript | o bundle do Angular 22 |
| Node.js | 22 LTS |
| PostgreSQL | 16 |
| Keycloak | 26.3.x (imagem `quay.io/keycloak/keycloak`) |
| Python | 3.12 |
| FastAPI | 0.116.x ou a estável do lockfile |
| Redis | 7 |
| Terraform | >= 1.9 |
| AWS provider | 5.x |

## Consequências

Lockfiles são a fonte operacional. Atualizações de patch entram por CI; major exige ADR novo.
