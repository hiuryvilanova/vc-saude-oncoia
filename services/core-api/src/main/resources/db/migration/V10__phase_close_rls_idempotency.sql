-- Encerramento do recorte sintético: TTL da idempotência e RLS fail-closed
-- em tabelas de tenant que ainda ficavam só no filtro da aplicação.
-- outbox_event permanece sem RLS: organization_id é nullable e o publicador
-- pode gravar sem GUC (jobs internos). Não cruzar tenant no outbox fica na aplicação.

ALTER TABLE idempotency_key
    ADD COLUMN expires_at TIMESTAMPTZ NOT NULL DEFAULT NOW() + INTERVAL '24 hours';

ALTER TABLE audit_event ENABLE ROW LEVEL SECURITY;
ALTER TABLE audit_event FORCE ROW LEVEL SECURITY;
ALTER TABLE idempotency_key ENABLE ROW LEVEL SECURITY;
ALTER TABLE idempotency_key FORCE ROW LEVEL SECURITY;
ALTER TABLE research_queue ENABLE ROW LEVEL SECURITY;
ALTER TABLE research_queue FORCE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS audit_event_tenant ON audit_event;
DROP POLICY IF EXISTS idempotency_key_tenant ON idempotency_key;
DROP POLICY IF EXISTS research_queue_tenant ON research_queue;

CREATE POLICY audit_event_tenant ON audit_event TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY idempotency_key_tenant ON idempotency_key TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);

CREATE POLICY research_queue_tenant ON research_queue TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
