-- Índice vetorial para candidatos RAG. A reranqueação híbrida (cosseno + FTS) ocorre no Java/SQL sobre o recorte.
CREATE INDEX IF NOT EXISTS ix_knowledge_chunk_embedding
    ON knowledge_chunk
    USING hnsw (embedding vector_cosine_ops);
