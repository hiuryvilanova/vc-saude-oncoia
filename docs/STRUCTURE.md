# Estrutura do repositório

Documento de estruturas do monorepositório **VC Saúde OncoIA**. Complementa o [README](../README.md) e a [arquitetura](architecture/ARCHITECTURE.md).

Princípio: um único repositório, limites de módulo claros, extração para microsserviço somente com justificativa (escala, segurança, tecnologia, equipe, ciclo de deploy, isolamento regulatório ou redução comprovada de acoplamento).

Estado: Fases 0–5 e ensaio sintético 6–7 encerrados. Fases 6–7 com dado real continuam bloqueadas.

---

## Árvore

```text
vc-saude-oncoia/
├── apps/
│   └── web/                         # Interface Angular (standalone, Material)
│       ├── src/
│       ├── e2e/                     # Playwright
│       ├── Dockerfile
│       └── README.md
│
├── services/
│   ├── core-api/                    # Núcleo transacional (Java 21 + Spring Boot)
│   │   ├── src/main/java/
│   │   ├── src/main/resources/
│   │   ├── src/test/java/
│   │   ├── Dockerfile
│   │   └── README.md
│   │
│   ├── ml-service/                  # Inferência por tipo de câncer
│   │   ├── app/                     # breast_dummy, breast_logreg
│   │   ├── tests/
│   │   ├── Dockerfile
│   │   └── README.md
│   │
│   ├── rag-service/                 # Recuperação extrativa (Fase 3)
│   │   ├── app/                     # engine, embedding, chunker
│   │   ├── tests/
│   │   ├── Dockerfile
│   │   └── README.md
│   │
│   └── ingestion-worker/            # Validação de lote (Fase 5)
│       ├── app/
│       ├── tests/
│       ├── Dockerfile
│       └── README.md
│
├── packages/
│   ├── api-contracts/               # OpenAPI
│   ├── event-contracts/             # Eventos de domínio (Outbox)
│   ├── fhir-profiles/               # Perfil Patient sintético
│   └── shared-schemas/              # JSON Schema de features e RAG
│
├── data/
│   ├── synthetic/                   # Gerador e fixtures sintéticos
│   ├── dictionaries/                # Aponta para docs/DATA-DICTIONARY.md
│   ├── quality-rules/               # Regras de qualidade
│   └── README.md
│
├── infra/
│   ├── docker/                      # Realm Keycloak, init Postgres, OTel, Nginx
│   ├── terraform/                   # Esqueleto; flags caras desligadas
│   └── scripts/
│
├── docs/
│   ├── architecture/
│   ├── adr/
│   ├── api/
│   ├── security/
│   ├── privacy/
│   ├── research/
│   ├── model-cards/
│   ├── dataset-cards/
│   ├── rag-cards/
│   ├── runbooks/
│   └── implementation/
│
├── .github/workflows/
├── .env.example
├── docker-compose.yml
├── Makefile
├── SECURITY.md
├── CONTRIBUTING.md
└── README.md
```

---

## Responsabilidade por pasta

### `apps/web`

Interface institucional para profissionais autorizados. Não contém regra de autorização definitiva: menus e guards apenas melhoram UX. Toda decisão de acesso ocorre no `core-api`.

Telas no recorte atual: login, painel, participantes, linha do tempo, avaliação, fila, conhecimento, RAG, importação, modelos, pesquisa (ensaio 6–7), auditoria. Menus apenas melhoram UX e são filtrados por papel; o backend continua autorizando.

### `services/core-api`

Monólito modular. Persistência e HTTP são adaptadores. Casos de uso ficam na camada de aplicação.

Não retorna entidades JPA. Não calcula risco clínico com LLM. Não mistura dados entre organizações.

A importação CSV/JSON/FHIR do demo executa no núcleo (`interop`). O worker valida lote; extração assíncrona completa fica para quando o volume exigir.

### `services/ml-service`

Único lugar autorizado a executar módulos de risco em processo Python. Recorte atual: `breast_dummy` (padrão) e `breast-research-logreg` sintético. Nenhum dos dois é modelo clínico.

### `services/rag-service`

Recuperação extrativa sobre documentos aprovados. Não calcula risco. Não indexa documento não aprovado. Não recupera conteúdo de outra organização.

### `services/ingestion-worker`

Validação de payload e regras de qualidade. No demo, o `core-api` registra o job e aplica a importação.

### `packages/`

Contratos versionados. Mudança incompatível exige nova versão de API ou de evento. O frontend e os serviços não compartilham código de domínio.

### `data/`

Somente dados sintéticos neste repositório. Todo registro gerado deve conter `synthetic: true`, `source: VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR` e `generatorVersion`.

### `infra/`

Compose para o laboratório local. Terraform para o piloto AWS, com flags desligadas por padrão para recursos caros (Multi-AZ, OpenSearch, SageMaker, réplicas). Redis aplica o rate limit da API. MinIO guarda a cópia durável dos documentos de conhecimento; o Postgres mantém o texto para FTS/RAG.

### `docs/`

Fonte da verdade para arquitetura, segurança, privacidade, pesquisa e operação. ADRs são imutáveis após aceitos; correções viram um ADR novo.

---

## Pacotes Java do núcleo (limites de módulo)

```text
br.vcsaude.oncoia.core
├── identity          # organizações, usuários, papéis, tenant
├── patient           # participante sintético, identificadores, proveniência, export FHIR
├── timeline          # sintomas, exames, laudos, eventos da jornada
├── assessment        # snapshot, chamada ao ML, persistência da avaliação
├── policy            # sugestão de prioridade (não altera fila assistencial)
├── review            # regras de revisão humana (override exige justificativa)
├── research          # ensaio sintético das Fases 6–7 (coorte, freeze, qualidade, temporal, externo, silencioso)
├── queue             # fila de pesquisa (não fila assistencial real)
├── knowledge         # documentos, aprovação, índice
├── rag               # consulta extrativa e sessões
├── interop           # importação CSV/JSON/FHIR e status DICOMweb
├── modelgov          # registro de modelos e versões
├── audit             # trilha de auditoria
├── reporting         # agregados do painel (via API de aplicação)
├── outbox            # eventos transacionais
└── shared            # segurança, tenancy, erros, observabilidade
```

Coortes de pesquisa ficam em `research`. `assessment` chama `policy`, `review`, `timeline` e `queue` só por API de aplicação.

Um módulo só chama outro por API de aplicação (serviço ou porta), nunca por repositório JPA alheio.

---

## Convenções

| Tema | Convenção |
|---|---|
| Idioma da UI | Português (Brasil); chaves em `apps/web/src/app/i18n/messages.pt-BR.ts` |
| Idioma do código | Inglês (identificadores); ADRs em português |
| API | `/api/v1/...`, Problem Details, correlation id |
| Idempotência | Header `Idempotency-Key` replaya POST já persistido (mesmo ator e organização) |
| IDs | UUID v7 (RFC 9562) em novos registros; seeds antigos permanecem v4 |
| Tempo | UTC no armazenamento; apresentação no fuso da organização |
| Exclusão clínica | Sem delete físico automático; status + retenção |
| Logs | Sem CPF, nome completo, prontuário, laudo integral, senha, token |
| Multi-tenant | `organization_id` obrigatório + RLS no PostgreSQL |
| Dados demo | coluna/flag `synthetic` |

---

## O que não vive neste repositório

- Dados pessoais reais
- Imagens DICOM reais
- Segredos (use `.env` local e Secrets Manager na nuvem)
- Artefatos de modelo treinados com dados reais
- Documentos clínicos sem origem, versão e aprovação
