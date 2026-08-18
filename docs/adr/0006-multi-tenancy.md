# ADR-0006 — Multi-tenancy

- Status: Aceito
- Data: 2026-08-17

## Decisão

Tenant = `Organization`. Toda entidade de negócio leva `organization_id`. O backend resolve o tenant pela associação usuário–organização, não por um header forjável. RLS no PostgreSQL como defesa em profundidade. Sem banco-por-tenant no piloto.

## Consequências

Consultas sempre filtradas; testes de isolamento são critério de aceite; RAG e ML recebem o id da organização e não pesquisam fora dele.

A API de execução usa o papel `oncoia_app` (não superuser). O Flyway continua no papel administrativo do Compose. Cada conexão da API aplica `app.organization_id`; as policies RLS são fail-closed quando o GUC está vazio.
