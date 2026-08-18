-- Participante sintético de demonstração (organização HMS).

INSERT INTO patient (
    id, organization_id, facility_id, pseudonym, display_name, birth_year, sex,
    status, source_system, synthetic, generator_source, generator_version, created_by, updated_by
) VALUES (
    'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
    '11111111-1111-4111-8111-111111111111',
    'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1',
    'SYN-DEMO01',
    'Participante Sintetica Demo',
    1958,
    'FEMALE',
    'ACTIVE',
    'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR',
    TRUE,
    'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR',
    '1.0.0',
    'seed',
    'seed'
);

INSERT INTO symptom (id, organization_id, patient_id, code, description, observed_on, created_by)
VALUES (
    'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee11',
    '11111111-1111-4111-8111-111111111111',
    'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
    'BREAST_LUMP',
    'Nódulo sintético à palpação',
    DATE '2026-07-20',
    'seed'
);

INSERT INTO risk_factor (id, organization_id, patient_id, code, description, observed_on, created_by)
VALUES (
    'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee12',
    '11111111-1111-4111-8111-111111111111',
    'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
    'FAMILY_HISTORY_BREAST',
    'Histórico familiar sintético de câncer de mama',
    DATE '2026-07-20',
    'seed'
);

INSERT INTO diagnostic_report (id, organization_id, patient_id, modality, birads, summary, observed_on, created_by)
VALUES (
    'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee13',
    '11111111-1111-4111-8111-111111111111',
    'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
    'MAMMOGRAPHY',
    4,
    'Laudo sintético de mamografia para laboratório. Não é exame real.',
    DATE '2026-07-28',
    'seed'
);

INSERT INTO clinical_timeline_event (id, organization_id, patient_id, event_type, event_date, title, detail, source_record_id, source_system)
VALUES
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee21', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
     'REGISTRATION', DATE '2026-07-20', 'Participante sintético registrado', 'SYN-DEMO01', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee22', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
     'SYMPTOM', DATE '2026-07-20', 'Sintoma: Nódulo sintético à palpação', 'BREAST_LUMP', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee11', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee23', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
     'RISK_FACTOR', DATE '2026-07-20', 'Fator: Histórico familiar sintético de câncer de mama', 'FAMILY_HISTORY_BREAST', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee12', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee24', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1',
     'DIAGNOSTIC_REPORT', DATE '2026-07-28', 'Laudo sintético MAMMOGRAPHY BI-RADS 4', 'Não é exame real', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee13', 'SEED');
