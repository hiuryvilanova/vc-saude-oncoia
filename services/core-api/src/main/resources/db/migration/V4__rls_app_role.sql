-- Papel de aplicação não-superuser + RLS à prova de dono da tabela.
-- O usuário POSTGRES_USER do Compose é superuser e ignora RLS; a API deve usar oncoia_app.

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'oncoia_app') THEN
        CREATE ROLE oncoia_app LOGIN PASSWORD 'oncoia_app_local_change_me' NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION;
    END IF;
END
$$;

GRANT USAGE ON SCHEMA public TO oncoia_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO oncoia_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO oncoia_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO oncoia_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO oncoia_app;

DO $$
BEGIN
    EXECUTE format('GRANT CONNECT ON DATABASE %I TO oncoia_app', current_database());
END
$$;

ALTER TABLE patient FORCE ROW LEVEL SECURITY;
ALTER TABLE symptom FORCE ROW LEVEL SECURITY;
ALTER TABLE risk_factor FORCE ROW LEVEL SECURITY;
ALTER TABLE diagnostic_report FORCE ROW LEVEL SECURITY;
ALTER TABLE clinical_timeline_event FORCE ROW LEVEL SECURITY;
ALTER TABLE risk_assessment FORCE ROW LEVEL SECURITY;
ALTER TABLE queue_entry FORCE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS patient_tenant ON patient;
DROP POLICY IF EXISTS symptom_tenant ON symptom;
DROP POLICY IF EXISTS risk_factor_tenant ON risk_factor;
DROP POLICY IF EXISTS diagnostic_report_tenant ON diagnostic_report;
DROP POLICY IF EXISTS timeline_tenant ON clinical_timeline_event;
DROP POLICY IF EXISTS assessment_tenant ON risk_assessment;
DROP POLICY IF EXISTS queue_entry_tenant ON queue_entry;

-- Sem GUC, a comparação com NULL filtra todas as linhas (fail-closed).
CREATE POLICY patient_tenant ON patient
    TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY symptom_tenant ON symptom
    TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY risk_factor_tenant ON risk_factor
    TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY diagnostic_report_tenant ON diagnostic_report
    TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY timeline_tenant ON clinical_timeline_event
    TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY assessment_tenant ON risk_assessment
    TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY queue_entry_tenant ON queue_entry
    TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
