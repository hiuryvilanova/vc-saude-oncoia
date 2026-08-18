# Dicionário de dados inicial

Campos do recorte sintético (Fases 0–5 e ensaio 6–7). Valores clínicos são sintéticos. Códigos (CID, BI-RADS) no demo são ilustrativos, não validação epidemiológica. A pasta `data/dictionaries/` aponta para este arquivo.

| Tabela | Campo | Tipo | Descrição |
|---|---|---|---|
| organization | id | uuid | Tenant |
| organization | name | varchar | Nome institucional sintético |
| organization | slug | varchar | Chave estável |
| facility | organization_id | uuid | Unidade |
| facility | name | varchar | Nome da unidade |
| user_account | idp_subject | varchar | `sub` do Keycloak |
| user_account | username | varchar | Sem PII real |
| user_organization | role | varchar | Papel no tenant |
| patient | organization_id | uuid | Participante |
| patient | pseudonym | varchar | Identificador de pesquisa |
| patient | display_name | varchar | Nome fictício |
| patient | birth_year | int | Minimização: ano, não data completa |
| patient | sex | varchar | `FEMALE`, `MALE`, `OTHER`, `UNKNOWN` |
| patient | synthetic | boolean | Sempre true no demo |
| symptom | code | varchar | Código interno (ex. `BREAST_LUMP`) |
| symptom | observed_on | date | Data do evento |
| diagnostic_report | modality | varchar | Ex. `MAMMOGRAPHY` |
| diagnostic_report | birads | int | 0–6 sintético, nullable |
| diagnostic_report | summary | varchar | Texto sintético curto |
| feature_snapshot | payload | jsonb | Features imutáveis |
| risk_assessment | status | varchar | Ver domínio |
| prediction | score | numeric | Dummy; não é probabilidade clínica validada |
| prediction | delay_risk_score | numeric | Dummy separado |
| human_review | decision | varchar | CONFIRM / OVERRIDE / … |
| human_review | justification | text | Obrigatório em OVERRIDE |
| queue_entry | suggested_priority | varchar | Da política |
| queue_entry | final_priority | varchar | Após revisão |
| audit_event | action | varchar | Código da ação |
| audit_event | resource_type | varchar | Tipo |
| audit_event | resource_id | uuid | Sem payload clínico |
| outbox_event | payload | jsonb | Sem identificadores diretos desnecessários |
| knowledge_document | status | varchar | DRAFT / APPROVED |
| knowledge_chunk | embedding | vector(64) | Hash determinístico de demo; índice HNSW (`ix_knowledge_chunk_embedding`) |
| rag_session | status | varchar | ANSWERED / INSUFFICIENT_EVIDENCE / BLOCKED / … |
| import_job | format | varchar | CSV / JSON / FHIR |
| research_protocol | real_data | boolean | Sempre false no demo; `true` é recusado |
| research_cohort | status | varchar | OPEN / FROZEN |
| research_cohort_member | birth_year | int | Cópia descritiva no freeze |
| research_silent_run | visible_to_care | boolean | Sempre false no ensaio |
| research_silent_run | interruption_reason | varchar | Ex. `ABSTENTION_RATE_ABOVE_THRESHOLD` |
| research_silent_prediction | abstained | boolean | Inferência de preview, sem fila |
