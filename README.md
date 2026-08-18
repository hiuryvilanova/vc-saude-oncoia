# VC Saúde OncoIA

Plataforma de pesquisa e apoio à decisão para a jornada de investigação oncológica.

> O VC Saúde OncoIA é uma plataforma de pesquisa e apoio à decisão que organiza dados, estima riscos previamente definidos, recupera evidências rastreáveis e apresenta informações para revisão profissional.

**Não é um sistema de diagnóstico.** O modelo preditivo estima um risco. A política de priorização transforma o resultado em uma sugestão operacional. O RAG recupera evidências e protocolos. O profissional autorizado toma a decisão.

> **O VC Saúde OncoIA não substitui o diagnóstico profissional.** Ele organiza dados, identifica situações que merecem revisão, recupera evidências rastreáveis e apoia estudos para tornar a jornada de investigação mais segura, transparente e eficiente.

| | |
|---|---|
| **Origem** | Caxias, Maranhão, Brasil |
| **Responsável pela proposta** | [Hiury Vilanova](https://www.linkedin.com/in/hiuryvilanova/) |
| **Público inicial** | hospitais, universidades, pesquisadores, gestores públicos e instituições interessadas |
| **Módulo inicial** | câncer de mama (arquitetura extensível a outros tipos) |
| **Dados do ambiente de demonstração** | exclusivamente sintéticos |

Ambiente de pesquisa e apoio à decisão. Resultados não representam diagnóstico e exigem revisão profissional. Todos os pacientes, exames, avaliações e resultados apresentados no ambiente de demonstração são sintéticos.

---

## Estado atual

| Fase | Nome | Status |
|---|---|---|
| 0 | Arquitetura e segurança | Entregue |
| 1 | Fundação técnica | Entregue (Compose no ar) |
| 2 | Primeiro corte vertical (fluxo demonstrativo) | Entregue e validado na UI (Playwright) |
| 3 | Base de conhecimento e RAG | Entregue no recorte sintético (extrativo, recusa, anti injeção) |
| 4 | Machine learning (baseline e governança) | Dummy padrão + baseline logístico sintético opcional |
| 5 | Interoperabilidade FHIR/CSV/JSON/DICOM | CSV/JSON/FHIR + export Patient; DICOMweb só status |
| 6 | Pesquisa retrospectiva com dados reais | Ensaio sintético encerrado; dado real bloqueado |
| 7 | Avaliação prospectiva silenciosa | Ensaio sintético encerrado; fluxo assistencial bloqueado |

O recorte atual implementa o fluxo demonstrativo:

```text
Login → participante sintético → dados clínicos sintéticos → avaliação
     → dummy (padrão) ou logreg sintético → política → revisão humana → fila → auditoria
     → protocolos aprovados → RAG extrativo (citação ou recusa)
     → importação CSV/JSON/FHIR
```

O dummy e o logístico **não são modelos clínicos**. Nenhuma conclusão clínica pode ser obtida a partir deles.

---

## Documentação

Comece por estes arquivos:

| Documento | Conteúdo |
|---|---|
| [docs/STRUCTURE.md](docs/STRUCTURE.md) | Estrutura do monorepositório e responsabilidade de cada pasta |
| [docs/architecture/ARCHITECTURE.md](docs/architecture/ARCHITECTURE.md) | Visão arquitetural, stack, módulos e decisões |
| [docs/architecture/C4.md](docs/architecture/C4.md) | Diagramas C4 (contexto, contêineres, componentes e fluxos) |
| [docs/architecture/DOMAIN-MODEL.md](docs/architecture/DOMAIN-MODEL.md) | Modelo de domínio e entidades |
| [docs/implementation/PHASES.md](docs/implementation/PHASES.md) | Fases, backlog, critérios de aceite e riscos |
| [docs/security/THREAT-MODEL.md](docs/security/THREAT-MODEL.md) | Modelo de ameaças inicial |
| [docs/security/IDENTITY-PROVIDERS.md](docs/security/IDENTITY-PROVIDERS.md) | Login Google e Microsoft via Keycloak |
| [SECURITY.md](SECURITY.md) | Política de segurança e reporte de vulnerabilidades |
| [docs/privacy/PRIVACY.md](docs/privacy/PRIVACY.md) | Privacidade, LGPD e minimização |
| [docs/research/PHASE-6-7-GATE.md](docs/research/PHASE-6-7-GATE.md) | Por que as Fases 6–7 estão bloqueadas |
| [docs/runbooks/AVAILABILITY.md](docs/runbooks/AVAILABILITY.md) | 24h/7: o que o Compose faz e o que só a nuvem faz |

ADRs em [docs/adr/](docs/adr/). Contratos em [packages/api-contracts/](packages/api-contracts/) e [packages/event-contracts/](packages/event-contracts/).

---

## Pré-requisitos

- Docker Desktop (ou Docker Engine + Compose v2)
- Make (opcional; no Windows, Git Bash, WSL ou `choco install make`)
- Para desenvolvimento fora do Compose: JDK 21, Node.js 22 LTS, Python 3.12, Maven 3.9+

---

## Execução local

```bash
cp .env.example .env
docker compose up --build
```

Equivalente com Make:

```bash
make setup
make start
```

Serviços locais:

| Serviço | URL |
|---|---|
| Aplicação web | http://localhost:4200 |
| Core API | http://localhost:8080 |
| OpenAPI | Desligado no perfil Docker (`application-docker.properties`). Contrato em `packages/api-contracts/openapi-v1.yaml`. |
| ML service (dummy + logreg) | http://localhost:8090 |
| RAG service (extrativo) | http://localhost:8091 |
| Ingestion worker (validação) | http://localhost:8092 |
| Keycloak | http://localhost:8081 |
| PostgreSQL | localhost:5433 (5432 interno; 5433 no host para não colidir com outros stacks). Flyway usa `oncoia`; a API usa `oncoia_app` (RLS). |
| Redis | localhost:6380 |
| OpenTelemetry Collector | localhost:4318 (OTLP HTTP; debug exporter, sem PII) |
| MinIO | localhost:9000 (API S3) / localhost:9001 (console). Documentos novos vão para o bucket `oncoia-knowledge`. |

### Usuários sintéticos de demonstração

Senha comum (somente local): `OncoIA!demo2026`

MFA (OTP) está **preparado** no realm (ação `CONFIGURE_TOTP` habilitada, não obrigatória no demo). Para exigir: Keycloak → Authentication → Required actions → Configure OTP → Default action.

Login com **Google** e **Microsoft** (Keycloak broker): preencha `GOOGLE_*` e `MICROSOFT_*` no `.env` e suba `keycloak-idp`. Redirects e passo a passo em [docs/security/IDENTITY-PROVIDERS.md](docs/security/IDENTITY-PROVIDERS.md).

| Usuário | Perfil |
|---|---|
| `admin` | SYSTEM_ADMIN |
| `orgadmin` | ORGANIZATION_ADMIN |
| `revisor` | CLINICAL_REVIEWER (+ AUDITOR no demo, para ver a trilha do corte vertical) |
| `pesquisador` | RESEARCHER |
| `regulacao` | REGULATION_ANALYST |
| `dados` | DATA_STEWARD |
| `curador` | KNOWLEDGE_CURATOR |
| `modelos` | MODEL_ADMIN |
| `auditor` | AUDITOR |

Essas credenciais **não devem** ser usadas fora do ambiente local. Altere-as antes de qualquer implantação compartilhada.

```bash
make seed    # carrega apenas dados sintéticos
make stop
make logs
make test
make e2e     # Playwright; exige Compose no ar (E2E=1)
```

---

## Posicionamento e restrições

O sistema **não pode**:

- emitir diagnóstico autônomo;
- informar que uma pessoa possui câncer com base apenas no modelo;
- recomendar tratamento ou prescrever medicamentos;
- substituir laudo ou avaliação profissional;
- alterar automaticamente uma fila assistencial real na fase de pesquisa;
- comunicar risco diretamente ao paciente na primeira versão;
- usar LLM para calcular risco clínico;
- usar texto do RAG como fonte do modelo preditivo;
- treinar automaticamente com decisões humanas;
- ocultar dados ausentes, baixa confiança, versão do modelo ou fontes do RAG;
- usar dados reais no ambiente público de demonstração;
- apresentar métricas simuladas como evidência clínica;
- apresentar o software como aprovado por autoridade regulatória.

Separação conceitual obrigatória:

1. **Modelo** estima um risco previamente definido.
2. **Política** transforma o resultado em sugestão operacional.
3. **RAG** recupera evidências rastreáveis.
4. **Profissional autorizado** decide.

---

## Arquitetura (resumo)

Monólito modular Java/Spring Boot para o núcleo transacional; serviços independentes para ML e RAG; worker de ingestão; Angular na interface; PostgreSQL + pgvector; Keycloak; Docker Compose no desenvolvimento; AWS (ECS Fargate, RDS, S3) no piloto.

```text
Usuário autorizado
        │
        ▼
Aplicação Angular
        │
        ▼
API Gateway / BFF
        │
        ▼
Core API Java + Spring Boot
        │
        ├──────────────┐
        ▼              ▼
 Serviço de ML    Serviço de RAG
```

Detalhes: [docs/architecture/ARCHITECTURE.md](docs/architecture/ARCHITECTURE.md).

---

## Licença e uso

Software em fase de pesquisa. Não aprovado para uso assistencial. Não utilizar dados pessoais reais neste repositório nem no ambiente de demonstração.
