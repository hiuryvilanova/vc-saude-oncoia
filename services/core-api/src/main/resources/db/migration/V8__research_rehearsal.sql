-- Ensaio sintético das Fases 6–7. Não habilita dado real nem fila assistencial.

CREATE TABLE research_protocol (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    title           VARCHAR(300) NOT NULL,
    cancer_type     VARCHAR(40)  NOT NULL DEFAULT 'BREAST',
    version_label   VARCHAR(40)  NOT NULL DEFAULT '0.1.0-rehearsal',
    inclusion_note  TEXT         NOT NULL,
    status          VARCHAR(40)  NOT NULL DEFAULT 'DRAFT',
    real_data       BOOLEAN      NOT NULL DEFAULT FALSE,
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120)
);

CREATE INDEX ix_research_protocol_org ON research_protocol (organization_id);

CREATE TABLE research_cohort (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    protocol_id     UUID         NOT NULL REFERENCES research_protocol (id),
    min_birth_year  INTEGER,
    max_birth_year  INTEGER,
    sex             VARCHAR(20),
    member_count    INTEGER      NOT NULL DEFAULT 0,
    status          VARCHAR(40)  NOT NULL DEFAULT 'OPEN',
    frozen_at       TIMESTAMPTZ,
    frozen_by       VARCHAR(120),
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120)
);

CREATE INDEX ix_research_cohort_org ON research_cohort (organization_id);

CREATE TABLE research_cohort_member (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    cohort_id       UUID         NOT NULL REFERENCES research_cohort (id),
    patient_id      UUID         NOT NULL REFERENCES patient (id),
    birth_year      INTEGER,
    sex             VARCHAR(20),
    UNIQUE (cohort_id, patient_id)
);

CREATE INDEX ix_research_member_org ON research_cohort_member (organization_id);

CREATE TABLE research_silent_run (
    id                   UUID PRIMARY KEY,
    organization_id      UUID         NOT NULL REFERENCES organization (id),
    cohort_id            UUID         NOT NULL REFERENCES research_cohort (id),
    model_key            VARCHAR(80)  NOT NULL,
    model_version        VARCHAR(40)  NOT NULL,
    status               VARCHAR(40)  NOT NULL,
    visible_to_care      BOOLEAN      NOT NULL DEFAULT FALSE,
    prediction_count     INTEGER      NOT NULL DEFAULT 0,
    abstained_count      INTEGER      NOT NULL DEFAULT 0,
    interruption_reason  VARCHAR(120),
    synthetic            BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by           VARCHAR(120)
);

CREATE INDEX ix_research_silent_org ON research_silent_run (organization_id);

CREATE TABLE research_silent_prediction (
    id                 UUID PRIMARY KEY,
    organization_id    UUID         NOT NULL REFERENCES organization (id),
    run_id             UUID         NOT NULL REFERENCES research_silent_run (id),
    patient_id         UUID         NOT NULL,
    abstained          BOOLEAN      NOT NULL,
    risk_band          VARCHAR(40),
    score              NUMERIC(6, 4),
    abstention_reason  VARCHAR(80)
);

CREATE INDEX ix_research_pred_org ON research_silent_prediction (organization_id);

INSERT INTO research_protocol (
    id, organization_id, title, cancer_type, version_label, inclusion_note, status, real_data, synthetic, created_by
) VALUES (
    '88888888-8888-4888-8888-888888888888',
    '11111111-1111-4111-8111-111111111111',
    'Ensaio sintético — jornada de mama (Caxias/MA)',
    'BREAST',
    '0.1.0-rehearsal',
    'Somente participantes sintéticos da organização. Não é protocolo CEP/CONEP. Não usa dado real.',
    'ACTIVE',
    FALSE,
    TRUE,
    'system'
);

ALTER TABLE research_protocol FORCE ROW LEVEL SECURITY;
ALTER TABLE research_protocol ENABLE ROW LEVEL SECURITY;
ALTER TABLE research_cohort FORCE ROW LEVEL SECURITY;
ALTER TABLE research_cohort ENABLE ROW LEVEL SECURITY;
ALTER TABLE research_cohort_member FORCE ROW LEVEL SECURITY;
ALTER TABLE research_cohort_member ENABLE ROW LEVEL SECURITY;
ALTER TABLE research_silent_run FORCE ROW LEVEL SECURITY;
ALTER TABLE research_silent_run ENABLE ROW LEVEL SECURITY;
ALTER TABLE research_silent_prediction FORCE ROW LEVEL SECURITY;
ALTER TABLE research_silent_prediction ENABLE ROW LEVEL SECURITY;

CREATE POLICY research_protocol_tenant ON research_protocol TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY research_cohort_tenant ON research_cohort TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY research_member_tenant ON research_cohort_member TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY research_silent_tenant ON research_silent_run TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY research_pred_tenant ON research_silent_prediction TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
