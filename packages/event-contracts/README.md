# Eventos de domínio (Fase 2)

Tipos emitidos via Outbox, sem PII desnecessária:

- PatientRegistered
- ClinicalDataReceived
- RiskAssessmentRequested
- FeatureSnapshotCreated
- PredictionGenerated
- PredictionAbstained
- PrioritizationSuggested
- HumanReviewCompleted
- QueuePriorityChanged

Publicação: `OutboxRelay` marca `published_at` e registra só `eventType` (sem PII).
