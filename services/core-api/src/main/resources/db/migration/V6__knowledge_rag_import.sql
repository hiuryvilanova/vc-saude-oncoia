-- Conhecimento, RAG e importação (Fases 3 e 5). Sem prontuário no índice de protocolos.

CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE knowledge_document (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    title           VARCHAR(300) NOT NULL,
    corpus          VARCHAR(40)  NOT NULL,
    cancer_type     VARCHAR(40)  NOT NULL DEFAULT 'BREAST',
    jurisdiction    VARCHAR(80)  NOT NULL DEFAULT 'BR-MA-CAXIAS-SYNTHETIC',
    issuer          VARCHAR(200) NOT NULL,
    source_url      VARCHAR(500),
    mime_type       VARCHAR(80)  NOT NULL DEFAULT 'text/plain',
    status          VARCHAR(40)  NOT NULL DEFAULT 'DRAFT',
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_by      VARCHAR(120),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX ix_knowledge_document_org ON knowledge_document (organization_id);

CREATE TABLE knowledge_document_version (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    document_id     UUID         NOT NULL REFERENCES knowledge_document (id),
    version_label   VARCHAR(40)  NOT NULL,
    body_text       TEXT         NOT NULL,
    checksum_sha256 VARCHAR(64)  NOT NULL,
    effective_from  DATE         NOT NULL,
    effective_to    DATE,
    status          VARCHAR(40)  NOT NULL DEFAULT 'PENDING_APPROVAL',
    approved_at     TIMESTAMPTZ,
    approved_by     VARCHAR(120),
    revoked_at      TIMESTAMPTZ,
    revoked_by      VARCHAR(120),
    indexed_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120),
    UNIQUE (document_id, version_label)
);

CREATE INDEX ix_knowledge_version_org ON knowledge_document_version (organization_id);

CREATE TABLE knowledge_chunk (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    document_id     UUID         NOT NULL REFERENCES knowledge_document (id),
    version_id      UUID         NOT NULL REFERENCES knowledge_document_version (id),
    chunk_index     INTEGER      NOT NULL,
    content         TEXT         NOT NULL,
    embedding       vector(64)   NOT NULL,
    search_vector   tsvector     GENERATED ALWAYS AS (to_tsvector('simple', coalesce(content, ''))) STORED,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX ix_knowledge_chunk_org ON knowledge_chunk (organization_id);
CREATE INDEX ix_knowledge_chunk_fts ON knowledge_chunk USING GIN (search_vector);
CREATE INDEX ix_knowledge_chunk_version ON knowledge_chunk (version_id);

CREATE TABLE rag_session (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    question        TEXT         NOT NULL,
    status          VARCHAR(40)  NOT NULL,
    answer          TEXT         NOT NULL,
    model_key       VARCHAR(80)  NOT NULL DEFAULT 'extractive-rag-stub',
    model_version   VARCHAR(40)  NOT NULL DEFAULT '0.1.0-demo',
    blocked_reason  VARCHAR(80),
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120)
);

CREATE INDEX ix_rag_session_org ON rag_session (organization_id);

CREATE TABLE rag_citation (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    session_id      UUID         NOT NULL REFERENCES rag_session (id),
    chunk_id        UUID         NOT NULL REFERENCES knowledge_chunk (id),
    document_title  VARCHAR(300) NOT NULL,
    version_label   VARCHAR(40)  NOT NULL,
    issuer          VARCHAR(200) NOT NULL,
    snippet         TEXT         NOT NULL,
    score           DOUBLE PRECISION NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE import_job (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    format          VARCHAR(20)  NOT NULL,
    status          VARCHAR(40)  NOT NULL,
    accepted_count  INTEGER      NOT NULL DEFAULT 0,
    rejected_count  INTEGER      NOT NULL DEFAULT 0,
    report          JSONB        NOT NULL DEFAULT '{}'::jsonb,
    source_system   VARCHAR(80)  NOT NULL,
    synthetic       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(120)
);

CREATE TABLE data_quality_issue (
    id              UUID PRIMARY KEY,
    organization_id UUID         NOT NULL REFERENCES organization (id),
    import_job_id   UUID         REFERENCES import_job (id),
    code            VARCHAR(80)  NOT NULL,
    message         TEXT         NOT NULL,
    raw_excerpt     VARCHAR(500),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

ALTER TABLE knowledge_document FORCE ROW LEVEL SECURITY;
ALTER TABLE knowledge_document ENABLE ROW LEVEL SECURITY;
ALTER TABLE knowledge_document_version FORCE ROW LEVEL SECURITY;
ALTER TABLE knowledge_document_version ENABLE ROW LEVEL SECURITY;
ALTER TABLE knowledge_chunk FORCE ROW LEVEL SECURITY;
ALTER TABLE knowledge_chunk ENABLE ROW LEVEL SECURITY;
ALTER TABLE rag_session FORCE ROW LEVEL SECURITY;
ALTER TABLE rag_session ENABLE ROW LEVEL SECURITY;
ALTER TABLE rag_citation FORCE ROW LEVEL SECURITY;
ALTER TABLE rag_citation ENABLE ROW LEVEL SECURITY;
ALTER TABLE import_job FORCE ROW LEVEL SECURITY;
ALTER TABLE import_job ENABLE ROW LEVEL SECURITY;
ALTER TABLE data_quality_issue FORCE ROW LEVEL SECURITY;
ALTER TABLE data_quality_issue ENABLE ROW LEVEL SECURITY;

CREATE POLICY knowledge_document_tenant ON knowledge_document TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY knowledge_version_tenant ON knowledge_document_version TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY knowledge_chunk_tenant ON knowledge_chunk TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY rag_session_tenant ON rag_session TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY rag_citation_tenant ON rag_citation TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY import_job_tenant ON import_job TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
CREATE POLICY data_quality_tenant ON data_quality_issue TO oncoia_app
    USING (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid)
    WITH CHECK (organization_id = NULLIF(current_setting('app.organization_id', true), '')::uuid);
