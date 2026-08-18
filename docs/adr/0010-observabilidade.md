# ADR-0010 — Observabilidade

- Status: Aceito
- Data: 2026-08-17

## Decisão

OpenTelemetry + Micrometer + logs JSON. Correlation ID obrigatório. Health/readiness/liveness no Actuator. Sem payload clínico em span, log ou métrica de label.

## Consequências

Collector no Compose é P1; na AWS, CloudWatch / OTLP. SLOs e runbooks evoluem com o tráfego real.
