ALTER TABLE knowledge_document_version
    ADD COLUMN object_key VARCHAR(500),
    ADD COLUMN storage_backend VARCHAR(20) NOT NULL DEFAULT 'postgres';
