# Fases, backlog, aceite e riscos

Fonte das anotações do prompt mestre. Este arquivo é o plano vivo de implementação.

---

## Objetivo desta entrega (Fases 0–5 + ensaio sintético 6–7)

Demonstrar, com dados sintéticos:

```text
Login → participante → dados clínicos → avaliação (dummy ou logreg)
→ política → revisão humana → fila → auditoria
→ conhecimento aprovado → RAG com citação ou recusa
→ importação CSV/JSON/FHIR e export FHIR
```

Fases 0–5 e o **ensaio sintético** das Fases 6–7 estão encerrados neste recorte. Fases 6–7 com **dado real** continuam bloqueadas (CEP/CONEP, DPO, jurídico). O ensaio cobre protocolo, coorte `synthetic=true`, freeze, qualidade, estratos, partição temporal descritiva, dois sítios simulados na mesma organização e avaliação silenciosa invisível à assistência. Não há portal do paciente, prescrição nem DICOM no relacional.

---

## Decisões desta onda

| Decisão | Escolha | ADR |
|---|---|---|
| Forma do núcleo | Monólito modular | 0001 |
| ML e RAG | Serviços separados | 0002 |
| Banco | PostgreSQL 16 + pgvector | 0003 |
| Tenant | `organization_id` + RLS | 0006 |
| Identidade | Keycloak OIDC + PKCE | 0008 |
| Nuvem piloto | AWS ECS Fargate, sem Kubernetes | 0009 / 0014 |
| Inferência atual | Dummy determinístico identificado | 0011 |
| LLM | Proibido para risco clínico | 0015 |
| Stack | Java 21, Spring Boot 4.1.0, Angular 22.1 | 0016 |

---

## Fases

### Fase 0 — Arquitetura e segurança

Entregar visão, escopo, C4, domínio, ameaças, fluxos, ADRs, backlog, aceite, dicionário inicial, contratos, plano de testes.

**Critério:** um profissional externo consegue entender o que o sistema é e o que ele recusa ser.

### Fase 1 — Fundação técnica

Monorepo, Compose, PostgreSQL, Keycloak, autenticação, organizações, usuários, permissões, Flyway, auditoria, observabilidade mínima, CI.

### Fase 2 — Primeiro corte vertical

Fluxo completo acima. Deve estar funcional antes da Fase 3.

### Fase 3 — Conhecimento e RAG

Upload, metadados, aprovação, chunking, embeddings hash 64-d, híbrido FTS+cosseno, rerank, citações, abstenção, anti injeção. Stub extrativo (não síntese clínica). LLM não calcula risco.

### Fase 4 — Machine learning

Baseline logístico sintético (`breast-research-logreg` `0.1.0-demo`) treinado no startup com seed fixo. Dummy permanece o padrão. Sem AUROC como evidência clínica.

### Fase 5 — Interoperabilidade

FHIR, CSV, JSON, validação, proveniência, DICOMweb apenas como status (sem DICOM no banco relacional).

### Fase 6 — Pesquisa retrospectiva

**Dado real:** somente após CEP/CONEP, jurídico e DPO.  
**Ensaio sintético (encerrado):** protocolo de laboratório, coorte só com `synthetic=true`, freeze, qualidade, estratos, partição temporal descritiva (mediana do ano de nascimento) e dois sítios simulados na mesma organização. Sem AUROC e sem cruzar tenant. Recusa `realData=true`.

### Fase 7 — Avaliação prospectiva silenciosa

**Fluxo assistencial real:** bloqueado.  
**Ensaio sintético (encerrado):** inferência sobre coorte congelada, `visibleToCare=false`, sem gravar na fila, interrupção se a taxa de abstenção passar de 40%.

---

## Backlog priorizado (P0 = corte atual)

### P0

1. Compose + Postgres + Keycloak + Redis
2. Login OIDC e seleção de organização
3. RBAC no backend
4. CRUD de participante sintético
5. Sintoma + laudo sintético + linha do tempo
6. Avaliação com snapshot imutável
7. Chamada ao dummy + abstenção por dados ausentes
8. Política de prioridade versionada
9. Revisão humana com justificativa em override
10. Fila de pesquisa
11. Auditoria consultável
12. Banners de não diagnóstico e dados sintéticos
13. Testes de domínio, autorização e isolamento
14. CI de lint/test no core-api

### P1 (logo após o corte)

- [x] Dashboard com contagens reais (não métricas clínicas inventadas)
- [x] RLS efetivo no PostgreSQL (`oncoia_app` + GUC + FORCE)
- [x] Seed rico (jornadas incompletas, OOD, atraso, isolamento)
- [x] OpenTelemetry Collector no Compose
- [x] Playwright do fluxo feliz (executar com `E2E=1`)

### P2 (Fase 3)

- [x] Governança documental e RAG seguro (extrativo, recusa, isolation, injection)

### P3 (Fase 4–5)

- [x] Baseline logístico sintético, model card, FHIR/CSV/JSON, stub DICOMweb

### P4 (ensaio sintético 6–7)

- [x] Portão, protocolo, coorte, freeze, qualidade, estratos
- [x] Partição temporal e dois sítios simulados (descritivo, sem AUROC)
- [x] Avaliação silenciosa invisível à assistência
- [x] RLS em `audit_event`, `idempotency_key` e `research_queue`; TTL de 24h na chave de idempotência
- [x] Testes de importação JSON/FHIR e interrupção silenciosa por abstenção >40%

### Ainda no recorte (não bloqueiam o ensaio)

- [ ] Playwright no CI (hoje só local com `E2E=1`)
- [ ] MFA obrigatório no realm (preparado; permanece opcional no demo)

### Bloqueados

- Dados reais, portal do paciente, prescrição, alteração de fila real, treino com imagem clínica real, MFA obrigatório no demo

---

## Critérios de aceite do MVP (checklist)

- [x] Ambiente inicia com Docker Compose
- [x] Login funcional (OIDC no ar; validar o clique no browser)
- [x] MFA preparado no realm
- [x] Autorização testada (testes automatizados)
- [x] Isolamento multi-tenant testado
- [x] Participante sintético criado
- [x] Linha do tempo funcional
- [x] Avaliação solicitada
- [x] Modelo demonstrativo identificado
- [x] Snapshot armazenado
- [x] Dados ausentes exibidos
- [x] Abstenção funcional
- [x] Revisão humana funcional
- [x] Override exige justificativa
- [x] Fila funcional
- [x] Documento enviado / aprovado / indexado (Fase 3)
- [x] Pergunta RAG com citação e recusa (Fase 3)
- [x] Prompt injection testado (Fase 3)
- [x] Auditoria funcional
- [x] Logs sem dados identificáveis (política + filtro; revisar na operação)
- [x] Testes automatizados do fluxo crítico
- [x] CI definido
- [x] Documentação da Fase 0
- [x] Dados marcados como sintéticos
- [x] Aviso de não diagnóstico visível
- [x] Nenhuma métrica simulada como validação clínica

Itens marcados referem-se ao **desenho e código desta onda**, não a evidência de execução em produção. Resultados de teste reais são registrados após a execução no ambiente.

---

## Riscos

| Risco | Mitigação |
|---|---|
| Interpretação do dummy como modelo clínico | Rotulagem, model card, ausência de AUROC fictício |
| Spring Boot 4.1 relativamente novo | Testcontainers, pin de versões, CI |
| Keycloak + Windows Docker | Realm importado; fallback documentado |
| Escopo excessivo | Não iniciar Fase 3 antes do corte vertical |
| Uso prematuro com dados reais | Bloqueio processual nas Fases 6–7 |
| Terraform criar custo AWS | Flags off; budgets |
| Dependência de LLM futuro | Porta abstrata; RAG recusa sem evidência |

---

## Plano de testes (Fase 2)

| Camada | O quê |
|---|---|
| Unidade | Completude, abstenção, política, justificativa, dummy determinístico |
| Integração | Flyway + Postgres Testcontainers, fluxo HTTP com JWT de teste |
| Arquitetura | Pacotes de domínio não dependem de adapters de outro módulo |
| Segurança | Papel sem permissão recebe 403; org B não lê paciente da org A |
| UI | Banners visíveis; fluxo feliz Playwright (P1) |

Não afirmar que testes passaram sem executá-los.

## Resultados reais desta onda (2026-08-17)

Executados neste ambiente:

- `services/ml-service`: **4 testes passaram** (dummy + logreg).
- `services/rag-service`: **4 testes passaram** (citação, recusa, injection, fora de escopo).
- `services/core-api`: **56 testes passaram** (núcleo + ensaio 6–7: gate, recusa de dado real, freeze, qualidade, estratos, temporal, externo, silencioso invisível à fila, interrupção por abstenção >40%, importação JSON/FHIR). Flyway v1–v11 no Testcontainers PostgreSQL 16.

- Playwright (`E2E=1`): login, fatia vertical, RAG e ensaio de pesquisa (gate bloqueado → coorte → freeze → partições → silencioso invisível).

```bash
docker compose ps
# http://localhost:4200  — login Keycloak (revisor / OncoIA!demo2026)
cd apps/web && E2E=1 npx playwright test
```
