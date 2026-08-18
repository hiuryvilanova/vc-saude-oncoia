-- VC Saúde OncoIA — schema inicial (Fase 1–2). Sem DROP. Sem dados reais.

CREATE TABLE organization (
    id              UUID PRIMARY KEY,
    name            VARCHAR(200) NOT NULL,
    slug            VARCHAR(80)  NOT NULL UNIQUE,
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_by      VARCHAR(120),
    version         BIGINT       NOT NULL DEFAULT 0,
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE facility (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    name            VARCHAR(200) NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_by      VARCHAR(120),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX ix_facility_org ON facility (organization_id);

CREATE TABLE user_account (
    id              UUID PRIMARY KEY,
    idp_subject     VARCHAR(120) NOT NULL UNIQUE,
    username        VARCHAR(120) NOT NULL,
    email           VARCHAR(200),
    selected_organization_id UUID REFERENCES organization (id),
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE user_organization (
    id              UUID PRIMARY KEY,
    user_id         UUID         NOT NULL REFERENCES user_account (id),
    organization_id UUID         NOT NULL REFERENCES organization (id),
    role            VARCHAR(60)  NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, organization_id, role)
);

CREATE INDEX ix_user_org_org ON user_organization (organization_id);

CREATE TABLE patient (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    facility_id     UUID         REFERENCES facility (id),
    pseudonym       VARCHAR(64)  NOT NULL,
    display_name    VARCHAR(200) NOT NULL,
    birth_year      INTEGER,
    sex             VARCHAR(20),
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE',
    source_system   VARCHAR(80)  NOT NULL DEFAULT 'UI',
    provenance_id   UUID,
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    generator_source VARCHAR(80) NOT NULL DEFAULT 'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR',
    generator_version VARCHAR(20) NOT NULL DEFAULT '1.0.0',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_by      VARCHAR(120),
    version         BIGINT       NOT NULL DEFAULT 0,
    UNIQUE (organization_id, pseudonym)
);

CREATE INDEX ix_patient_org ON patient (organization_id);

CREATE TABLE patient_identifier (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    system          VARCHAR(80)  NOT NULL,
    value           VARCHAR(120) NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE symptom (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    code            VARCHAR(80)  NOT NULL,
    description     VARCHAR(300) NOT NULL,
    observed_on     DATE         NOT NULL,
    source_system   VARCHAR(80)  NOT NULL DEFAULT 'UI',
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120)
);

CREATE TABLE risk_factor (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    code            VARCHAR(80)  NOT NULL,
    description     VARCHAR(300) NOT NULL,
    observed_on     DATE         NOT NULL,
    source_system   VARCHAR(80)  NOT NULL DEFAULT 'UI',
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120)
);

CREATE TABLE diagnostic_report (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    modality        VARCHAR(80)  NOT NULL,
    birads          INTEGER,
    summary         VARCHAR(500),
    observed_on     DATE         NOT NULL,
    source_system   VARCHAR(80)  NOT NULL DEFAULT 'UI',
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120)
);

CREATE TABLE clinical_timeline_event (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    event_type      VARCHAR(80)  NOT NULL,
    event_date      DATE         NOT NULL,
    title           VARCHAR(200) NOT NULL,
    detail          VARCHAR(500),
    source_record_id UUID,
    source_system   VARCHAR(80)  NOT NULL DEFAULT 'UI',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_timeline_patient ON clinical_timeline_event (organization_id, patient_id, event_date);

CREATE TABLE model_registry (
    id              UUID PRIMARY KEY,
    model_key       VARCHAR(80)  NOT NULL UNIQUE,
    name            VARCHAR(200) NOT NULL,
    cancer_type     VARCHAR(40)  NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE model_version (
    id              UUID PRIMARY KEY,
    model_id        UUID         NOT NULL REFERENCES model_registry (id),
    version         VARCHAR(40)  NOT NULL,
    outcome         VARCHAR(200) NOT NULL,
    status          VARCHAR(40)  NOT NULL,
    demo            BOOLEAN      NOT NULL DEFAULT TRUE,
    card_path       VARCHAR(300),
    UNIQUE (model_id, version)
);

CREATE TABLE prioritization_policy (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    cancer_type     VARCHAR(40)  NOT NULL,
    name            VARCHAR(200) NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE prioritization_policy_version (
    id              UUID PRIMARY KEY,
    policy_id       UUID         NOT NULL REFERENCES prioritization_policy (id),
    version         VARCHAR(40)  NOT NULL,
    effective_from  DATE         NOT NULL,
    rules_json      JSONB        NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE risk_assessment (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    cancer_type     VARCHAR(40)  NOT NULL,
    status          VARCHAR(40)  NOT NULL,
    model_key       VARCHAR(80),
    model_version   VARCHAR(40),
    policy_version  VARCHAR(40),
    completeness    NUMERIC(5,4),
    abstention_reason VARCHAR(80),
    suggested_priority VARCHAR(40),
    final_priority  VARCHAR(40),
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_by      VARCHAR(120),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE feature_snapshot (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    assessment_id   UUID         NOT NULL UNIQUE REFERENCES risk_assessment (id),
    schema_version  VARCHAR(20)  NOT NULL,
    payload         JSONB        NOT NULL,
    critical_fields_missing JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE prediction (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    assessment_id   UUID         NOT NULL UNIQUE REFERENCES risk_assessment (id),
    score           NUMERIC(6,4),
    delay_risk_score NUMERIC(6,4),
    risk_band       VARCHAR(40),
    confidence      NUMERIC(6,4),
    uncertainty_lower NUMERIC(6,4),
    uncertainty_upper NUMERIC(6,4),
    out_of_distribution BOOLEAN NOT NULL DEFAULT FALSE,
    generated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE prediction_factor (
    id              UUID PRIMARY KEY,
    prediction_id   UUID         NOT NULL REFERENCES prediction (id),
    name            VARCHAR(80)  NOT NULL,
    direction       VARCHAR(20)  NOT NULL,
    importance      NUMERIC(6,4) NOT NULL,
    display_value   VARCHAR(120) NOT NULL
);

CREATE TABLE human_review (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    assessment_id   UUID         NOT NULL REFERENCES risk_assessment (id),
    decision        VARCHAR(40)  NOT NULL,
    justification   VARCHAR(1000),
    final_priority  VARCHAR(40)  NOT NULL,
    reviewer        VARCHAR(120) NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE research_queue (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    name            VARCHAR(200) NOT NULL,
    cancer_type     VARCHAR(40)  NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE queue_entry (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    queue_id        UUID         NOT NULL REFERENCES research_queue (id),
    assessment_id   UUID         NOT NULL REFERENCES risk_assessment (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    suggested_priority VARCHAR(40) NOT NULL,
    final_priority  VARCHAR(40)  NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'OPEN',
    entered_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    justification   VARCHAR(1000)
);

CREATE TABLE audit_event (
    id              UUID PRIMARY KEY,
    organization_id UUID,
    actor           VARCHAR(120),
    action          VARCHAR(80)  NOT NULL,
    resource_type   VARCHAR(80)  NOT NULL,
    resource_id     UUID,
    result          VARCHAR(40)  NOT NULL,
    correlation_id  VARCHAR(80),
    ip              VARCHAR(80),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_audit_org_time ON audit_event (organization_id, created_at DESC);

CREATE TABLE outbox_event (
    id              UUID PRIMARY KEY,
    organization_id UUID,
    event_type      VARCHAR(80)  NOT NULL,
    event_version   INTEGER      NOT NULL DEFAULT 1,
    aggregate_id    UUID         NOT NULL,
    payload         JSONB        NOT NULL,
    correlation_id  VARCHAR(80),
    actor_id        VARCHAR(120),
    occurred_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    published_at    TIMESTAMPTZ
);

CREATE TABLE idempotency_key (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL,
    actor           VARCHAR(120) NOT NULL,
    idem_key        VARCHAR(120) NOT NULL,
    request_hash    VARCHAR(64)  NOT NULL,
    response_body   JSONB,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (organization_id, actor, idem_key)
);

-- RLS como defesa em profundidade. A aplicação também filtra organization_id.
ALTER TABLE patient ENABLE ROW LEVEL SECURITY;
ALTER TABLE symptom ENABLE ROW LEVEL SECURITY;
ALTER TABLE risk_factor ENABLE ROW LEVEL SECURITY;
ALTER TABLE diagnostic_report ENABLE ROW LEVEL SECURITY;
ALTER TABLE clinical_timeline_event ENABLE ROW LEVEL SECURITY;
ALTER TABLE risk_assessment ENABLE ROW LEVEL SECURITY;
ALTER TABLE queue_entry ENABLE ROW LEVEL SECURITY;

CREATE POLICY patient_tenant ON patient
    USING (organization_id::text = COALESCE(current_setting('app.organization_id', true), organization_id::text));
CREATE POLICY symptom_tenant ON symptom
    USING (organization_id::text = COALESCE(current_setting('app.organization_id', true), organization_id::text));
CREATE POLICY risk_factor_tenant ON risk_factor
    USING (organization_id::text = COALESCE(current_setting('app.organization_id', true), organization_id::text));
CREATE POLICY diagnostic_report_tenant ON diagnostic_report
    USING (organization_id::text = COALESCE(current_setting('app.organization_id', true), organization_id::text));
CREATE POLICY timeline_tenant ON clinical_timeline_event
    USING (organization_id::text = COALESCE(current_setting('app.organization_id', true), organization_id::text));
CREATE POLICY assessment_tenant ON risk_assessment
    USING (organization_id::text = COALESCE(current_setting('app.organization_id', true), organization_id::text));
CREATE POLICY queue_entry_tenant ON queue_entry
    USING (organization_id::text = COALESCE(current_setting('app.organization_id', true), organization_id::text));
