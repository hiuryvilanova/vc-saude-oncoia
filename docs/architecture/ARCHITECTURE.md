# Arquitetura — VC Saúde OncoIA

Versão: 0.6.1-recorte-sincronizado  
Status: vigente para o piloto de pesquisa com dados sintéticos (Fases 0–5 + ensaio 6–7)  
Complementos: [C4](C4.md), [modelo de domínio](DOMAIN-MODEL.md), [ADRs](../adr/), [ameaças](../security/THREAT-MODEL.md), [estrutura](../STRUCTURE.md)

---

## 1. Resumo executivo

O VC Saúde OncoIA é uma plataforma de **pesquisa e apoio à decisão**. Organiza a jornada de investigação oncológica, estima riscos previamente definidos por módulos versionados, aplica políticas de priorização, exige revisão humana e recupera evidências rastreáveis.

Arquitetura híbrida:

- **Monólito modular** (`core-api`) para o núcleo transacional.
- **Serviço de ML** independente (tecnologia Python, ciclo de artefato próprio, isolamento de inferência).
- **Serviço de RAG** independente (índices, embeddings, LLM, governança documental).
- **Worker de ingestão** para lotes e interoperabilidade.
- **Eventos via Outbox** somente onde a publicação confiável gera benefício.

Não iniciamos com dezenas de microsserviços. Não usamos Kubernetes no piloto. Não acoplamos o domínio a um único provedor de LLM.

---

## 2. Posicionamento técnico obrigatório

| Componente | Faz | Não faz |
|---|---|---|
| Módulo de ML | Estima risco de desfecho definido e risco de atraso | Diagnosticar, tratar, substituir laudo |
| Política | Sugere prioridade operacional | Alterar fila assistencial real na fase de pesquisa |
| RAG | Recupera trechos de documentos aprovados | Calcular risco ou inventar evidência |
| Profissional | Confirma, altera ou recusa, com justificativa | Ser substituído pelo software |
| Core API | Orquestra, autoriza, audita, isola tenant | Treinar modelo com cliques do usuário |

Toda avaliação exibe: *Ambiente de pesquisa e apoio à decisão. Este resultado não representa diagnóstico e exige revisão profissional.*

No ambiente de demonstração: *Todos os pacientes, exames, avaliações e resultados apresentados são sintéticos.*

---

## 3. Stack congelada (ADR-0016)

| Camada | Escolha | Justificativa |
|---|---|---|
| Linguagem do núcleo | Java 21 LTS | LTS até 2031, suporte nativo no Spring Boot 4.1 |
| Núcleo | Spring Boot 4.1.0 | Linha OSS vigente em agosto/2026 (3.5 encerrou em 30/06/2026) |
| Segurança | Spring Security + OAuth 2.0 / OIDC | Authorization Code + PKCE no browser; resource server na API |
| Persistência | Spring Data JPA, Hibernate, Flyway, PostgreSQL 16 | Transações, migrations, RLS |
| Vetores | pgvector no mesmo PostgreSQL | Menor superfície no piloto; índice único por finalidade |
| Frontend | Angular 22.1, TypeScript strict, componentes standalone, Angular Material | Versão ativa; Signal Forms e acessibilidade estáveis |
| Testes web | Karma/Vitest unitário + Playwright E2E | Contrato do prompt mestre |
| ML / RAG | Python 3.12, FastAPI, Pydantic, scikit-learn | Isolamento de runtime e biblioteca científica |
| Identidade | Keycloak 26 | IdP local reproduzível; MFA preparável |
| Cache / fila local | Redis 7 | Rate limit da API; fallback em memória se o Redis cair |
| Objetos | MinIO (S3 API) | Cópia durável de documentos; FTS/RAG continua no PostgreSQL |
| Observabilidade | OpenTelemetry, Micrometer, logs JSON (ECS) | Collector no Compose; sem payload clínico |
| IaC | Terraform, AWS ECS Fargate | Piloto sem Kubernetes |
| Containers | Docker Compose v2 | `docker compose up --build` |

Versões exatas de bibliotecas transitivas ficam nos lockfiles (`pom.xml`, `package-lock.json`, `requirements.txt`).

---

## 4. Estilos e padrões

- Clean Architecture / Ports and Adapters no `core-api`
- DDD pragmático: agregados pequenos, VOs, eventos de domínio, casos de uso explícitos
- DTOs próprios nas bordas HTTP e de mensageria
- Transação + Outbox para eventos
- Idempotência: header `Idempotency-Key` replaya POST já persistido para o mesmo ator e organização; a chave expira em 24 horas
- Problem Details (RFC 9457)
- Multi-tenancy por `organization_id` com Row-Level Security
- Separação entre identidade clínica e identidade de pesquisa (pseudônimo)

---

## 5. Multi-tenancy

1. O token OIDC identifica a pessoa.
2. A pessoa seleciona uma organização da qual é membro.
3. O backend grava a seleção na sessão de aplicação (não no JWT de terceiros).
4. Toda query inclui `organization_id` do contexto.
5. O PostgreSQL aplica RLS como defesa em profundidade.
6. Não há recuperação cruzada entre instituições, inclusive no RAG.

Break-glass é perfil temporário, auditado, com prazo e justificativa. No recorte atual existe só o esqueleto de permissão.

---

## 6. Segurança desde o primeiro commit

- TLS nas bordas; HTTP apenas na rede Docker interna
- Segredos fora do Git (`.env` / Secrets Manager)
- Autorização RBAC + checagem de recurso no backend
- Auditoria de acesso, predição, revisão, mudança de prioridade e exportação
- Logs sem identificadores diretos
- Uploads com allowlist de MIME, tamanho e checksum (preparado na ingestão)
- Rate limiting na API (Redis no Compose; janela em memória nos testes e se o Redis cair)

Detalhes: [SECURITY.md](../../SECURITY.md) e [THREAT-MODEL.md](../security/THREAT-MODEL.md).

---

## 7. Disponibilidade

Meta institucional: operação contínua (24h/7). O Compose local **não** cumpre essa meta: um único host, sem Multi-AZ. Contêineres usam `restart: unless-stopped` para voltar após queda do processo.

24h/7 de verdade é o piloto AWS (ADR-0009 / 0014): ECS Fargate com mais de uma tarefa, ALB, RDS com backup, IdP fora de `start-dev`. Detalhe operacional: [AVAILABILITY.md](../runbooks/AVAILABILITY.md). Recursos caros continuam atrás de flag até haver conta e orçamento.

---

## 8. Observabilidade

- `X-Correlation-Id` gerado ou propagado em toda requisição
- Health `/actuator/health`, readiness e liveness
- Métricas de latência, erro, abstenção e filas
- Sem conteúdo clínico em spans ou logs

---

## 9. Evolução

| Extração futura | Condição |
|---|---|
| Identity | Só se houver IdP institucional obrigatório diferente |
| Audit store | Se volume ou retenção jurídica exigir armazenamento separado |
| Reporting | Se consultas analíticas prejudicarem o OLTP |
| DICOM gateway | Quando houver PACS parceiro e DICOMweb acordado |

O ensaio sintético das Fases 6 e 7 está no recorte `0.6.1-recorte-sincronizado`. Fases 6 e 7 com **dados reais** e uso silencioso assistencial exigem comitê clínico-científico, base legal, RIPD e autorização institucional. Não são ativadas por flag de código.
