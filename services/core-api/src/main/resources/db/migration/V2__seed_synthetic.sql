-- Dados exclusivamente sintéticos.

INSERT INTO organization (id, name, slug, created_by, synthetic)
VALUES
    ('11111111-1111-4111-8111-111111111111', 'Hospital Municipal Sintético de Caxias', 'hms-caxias', 'seed', TRUE),
    ('22222222-2222-4222-8222-222222222222', 'Universidade Estadual Sintética', 'ues-caxias', 'seed', TRUE);

INSERT INTO facility (id, organization_id, name, created_by)
VALUES
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1', '11111111-1111-4111-8111-111111111111', 'Unidade de Mama — Caxias (sintético)', 'seed'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2', '22222222-2222-4222-8222-222222222222', 'Ambulatório de Pesquisa (sintético)', 'seed');

INSERT INTO model_registry (id, model_key, name, cancer_type, status)
VALUES ('bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb1', 'breast-research-dummy', 'Módulo demonstrativo de mama', 'BREAST', 'ACTIVE');

INSERT INTO model_version (id, model_id, version, outcome, status, demo, card_path)
VALUES (
    'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb2',
    'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb1',
    '0.1.0-demo',
    'Heurística demonstrativa — não é desfecho clínico validado',
    'ACTIVE',
    TRUE,
    'docs/model-cards/breast-research-dummy.md'
);

INSERT INTO prioritization_policy (id, organization_id, cancer_type, name, status)
VALUES
    ('cccccccc-cccc-4ccc-8ccc-ccccccccccc1', '11111111-1111-4111-8111-111111111111', 'BREAST', 'Política demonstrativa mama HMS', 'ACTIVE'),
    ('cccccccc-cccc-4ccc-8ccc-ccccccccccc2', '22222222-2222-4222-8222-222222222222', 'BREAST', 'Política demonstrativa mama UES', 'ACTIVE');

INSERT INTO prioritization_policy_version (id, policy_id, version, effective_from, rules_json, status)
VALUES
    ('cccccccc-cccc-4ccc-8ccc-cccccccccc11', 'cccccccc-cccc-4ccc-8ccc-ccccccccccc1', '1.0.0-demo', DATE '2026-01-01',
     '{"highScore":0.70,"intermediateScore":0.40,"highDelay":0.60,"abstentionPriority":"MANUAL_REVIEW"}'::jsonb, 'ACTIVE'),
    ('cccccccc-cccc-4ccc-8ccc-cccccccccc12', 'cccccccc-cccc-4ccc-8ccc-ccccccccccc2', '1.0.0-demo', DATE '2026-01-01',
     '{"highScore":0.70,"intermediateScore":0.40,"highDelay":0.60,"abstentionPriority":"MANUAL_REVIEW"}'::jsonb, 'ACTIVE');

INSERT INTO research_queue (id, organization_id, name, cancer_type, status)
VALUES
    ('dddddddd-dddd-4ddd-8ddd-ddddddddddd1', '11111111-1111-4111-8111-111111111111', 'Fila de pesquisa — investigação mama', 'BREAST', 'ACTIVE'),
    ('dddddddd-dddd-4ddd-8ddd-ddddddddddd2', '22222222-2222-4222-8222-222222222222', 'Fila de pesquisa — investigação mama', 'BREAST', 'ACTIVE');
