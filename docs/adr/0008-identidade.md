# ADR-0008 — Identidade

- Status: Aceito
- Data: 2026-08-17

## Decisão

Keycloak como IdP do laboratório local. OIDC Authorization Code + PKCE. Papéis de realm mapeados para autoridades Spring. Espelho local de usuário para auditoria e vínculo com organizações. MFA configurável no realm; obrigatoriedade é passo operacional seguinte.

Google e Microsoft entram só como Identity Brokers do Keycloak (não como IdP direto da API). O primeiro login federado no demo recebe só `RESEARCHER`. Guia operacional: [IDENTITY-PROVIDERS.md](../security/IDENTITY-PROVIDERS.md).

## Consequências

Testes usam JWT emitido por `spring-security-test` / decoder de teste, sem Keycloak obrigatório no unitário.
