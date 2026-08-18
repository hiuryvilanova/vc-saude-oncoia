# Modelo de domínio

Escopo: Fase 0 (visão completa), recorte persistido na Fase 2 (marcado com **F2**) e ensaio sintético 6–7 (marcado com **F6s**). Entidades de dado real (consentimento, base legal) continuam pendentes.

Não há exclusão física automática de dados clínicos. Status, retenção, bloqueio e descarte são políticas explícitas.

---

## 1. Campos transversais

Quando aplicável:

| Campo | Uso |
|---|---|
| `id` | UUID |
| `organization_id` | Isolamento de tenant |
| `created_at` / `created_by` | Proveniência de criação |
| `updated_at` / `updated_by` | Auditoria técnica (não substitui `audit_event`) |
| `version` | Lock otimista |
| `status` | Ciclo de vida |
| `source_system` | Origem (UI, CSV, FHIR, gerador sintético) |
| `provenance_id` | Ligação com importação |
| `synthetic` | Obrigatório `true` no ambiente de demonstração |

---

## 2. Agregados

```mermaid
flowchart TB
    subgraph identity [Identity]
      Org[Organization F2]
      Fac[Facility F2]
      User[User F2]
      Role[Role F2]
      UO[UserOrganization F2]
    end
    subgraph patient [Patient Registry]
      Pat[Patient F2]
      Pid[PatientIdentifier F2]
      RS[ResearchSubject]
    end
    subgraph timeline [Clinical Timeline]
      Enc[Encounter]
      Sym[Symptom F2]
      RF[RiskFactor F2]
      Obs[Observation]
      Cond[Condition]
      DR[DiagnosticReport F2]
      PR[PathologyReport]
      Img[ImagingStudy]
      CTE[ClinicalTimelineEvent F2]
    end
    subgraph assess [Risk and priority]
      RA[RiskAssessment F2]
      FS[FeatureSnapshot F2]
      Pred[Prediction F2]
      PF[PredictionFactor F2]
      Pol[PrioritizationPolicy F2]
      HR[HumanReview F2]
      Q[Queue F2]
      QE[QueueEntry F2]
    end
    Org --> Fac
    Org --> UO
    User --> UO
    Org --> Pat
    Pat --> Pid
    Pat --> CTE
    Pat --> Sym
    Pat --> DR
    Pat --> RA
    RA --> FS
    RA --> Pred
    RA --> HR
    Pred --> PF
    Pol --> RA
    Q --> QE
    QE --> RA
```

---

## 3. Regras de invariante (Fase 2)

1. `Patient` pertence a exatamente uma `Organization`.
2. Identificador de pesquisa (`pseudonym`) não é o nome civil. No demo o nome também é fictício.
3. `FeatureSnapshot` é imutável após `CREATED`.
4. `Prediction` referencia `model_id` + `model_version` obrigatórios.
5. Avaliação com campos críticos ausentes permanece `ABSTAINED`; não inventa score.
6. `HumanReview` com `OVERRIDE` exige justificativa não vazia.
7. `QueueEntry.final_priority` só existe após revisão (ou política explícita de “pendente”).
8. Eventos de timeline não apagam o anterior: novo evento + status.
9. Auditoria é append-only.

---

## 4. Catálogo de entidades

| Entidade | Fase | Notas |
|---|---|---|
| Organization | F2 | Tenant |
| Facility | F2 | Unidade |
| User | F2 | Espelho local do IdP |
| Role / Permission / UserOrganization | F2 | RBAC |
| Patient / PatientIdentifier | F2 | Participante sintético |
| ResearchProtocol / ResearchCohort / Membership / SilentRun | F6s | Ensaio sintético: freeze, qualidade, temporal, externo, silencioso; `realData` recusado |
| Encounter, Observation, Condition, FamilyHistory, ServiceRequest | F2 parcial / F5 | Sintoma e laudo entram no corte vertical |
| Symptom, RiskFactor, DiagnosticReport | F2 | |
| PathologyReport, ImagingStudy, ClinicalDocument | F4–F5 | |
| ClinicalTimelineEvent | F2 | Projeção da jornada |
| Queue / QueueEntry | F2 | Fila de pesquisa |
| PrioritizationPolicy / Version | F2 | Regras demonstrativas versionadas |
| RiskAssessment, FeatureSnapshot, Prediction, PredictionFactor | F2 | Dummy |
| Model / ModelVersion / ModelDeployment | F2 registro / F4 métricas | |
| HumanReview | F2 | |
| KnowledgeDocument / Version / Chunk | F3 | |
| EvidenceCitation, RagSession / Question / Response | F3 | |
| DataQualityIssue | F5 | |
| ConsentRecord, LegalBasisRecord, DataProcessingPurpose | F6 real | Pendência jurídica; ensaio sintético não cria essas tabelas |
| AuditEvent, SecurityEvent | F2 | |
| OutboxEvent | F2 | |

---

## 5. Enumerations iniciais

**CancerType:** `BREAST` (ativo), `CERVICAL`, `COLORECTAL`, `LUNG`, `PROSTATE`, `SKIN` (reservados).

**RiskBand:** `LOW`, `INTERMEDIATE`, `HIGH`, `UNKNOWN`.

**SuggestedPriority:** `ROUTINE`, `MANUAL_REVIEW`, `HIGH`, `URGENT`.

**AssessmentStatus:** `REQUESTED`, `SNAPSHOTTED`, `PREDICTED`, `ABSTAINED`, `POLICY_APPLIED`, `REVIEWED`, `FAILED`.

**ReviewDecision:** `CONFIRM`, `OVERRIDE`, `INSUFFICIENT_DATA`, `REQUEST_INFO`.

**RagStatus (F3):** `ANSWERED`, `INSUFFICIENT_EVIDENCE`, `CONFLICTING_EVIDENCE`, `OUT_OF_SCOPE`, `BLOCKED`.

Não existe “score genérico de câncer”. Cada tipo tem módulo próprio.
