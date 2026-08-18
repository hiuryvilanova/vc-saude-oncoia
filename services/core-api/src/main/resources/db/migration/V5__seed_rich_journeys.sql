-- Jornadas sintéticas adicionais: incompleta, OOD, atraso e isolamento entre orgs.
-- Não são casos clínicos reais.

INSERT INTO patient (
    id, organization_id, facility_id, pseudonym, display_name, birth_year, sex,
    status, source_system, synthetic, generator_source, generator_version, created_by, updated_by
) VALUES
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee2',
        '11111111-1111-4111-8111-111111111111',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1',
        'SYN-INCOMP',
        'Participante Sintetica Incompleta',
        NULL,
        NULL,
        'ACTIVE',
        'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR',
        TRUE, 'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR', '1.0.0', 'seed', 'seed'
    ),
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee3',
        '11111111-1111-4111-8111-111111111111',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1',
        'SYN-OOD',
        'Participante Sintetica Fora de Distribuicao',
        2015,
        'FEMALE',
        'ACTIVE',
        'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR',
        TRUE, 'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR', '1.0.0', 'seed', 'seed'
    ),
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4',
        '11111111-1111-4111-8111-111111111111',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1',
        'SYN-DELAY',
        'Participante Sintetica Com Atraso',
        1952,
        'FEMALE',
        'ACTIVE',
        'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR',
        TRUE, 'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR', '1.0.0', 'seed', 'seed'
    ),
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee5',
        '22222222-2222-4222-8222-222222222222',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2',
        'SYN-UES01',
        'Participante Sintetica da UES',
        1964,
        'FEMALE',
        'ACTIVE',
        'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR',
        TRUE, 'VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR', '1.0.0', 'seed', 'seed'
    );

INSERT INTO symptom (id, organization_id, patient_id, code, description, observed_on, created_by)
VALUES
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee31',
        '11111111-1111-4111-8111-111111111111',
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee3',
        'BREAST_LUMP',
        'Nódulo sintético (jornada OOD)',
        DATE '2026-07-01',
        'seed'
    ),
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee41',
        '11111111-1111-4111-8111-111111111111',
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4',
        'BREAST_LUMP',
        'Nódulo sintético com atraso deliberado na jornada',
        DATE '2025-12-01',
        'seed'
    ),
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee51',
        '22222222-2222-4222-8222-222222222222',
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee5',
        'BREAST_LUMP',
        'Nódulo sintético na organização UES',
        DATE '2026-07-15',
        'seed'
    );

INSERT INTO risk_factor (id, organization_id, patient_id, code, description, observed_on, created_by)
VALUES
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee42',
        '11111111-1111-4111-8111-111111111111',
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4',
        'FAMILY_HISTORY_BREAST',
        'Histórico familiar sintético',
        DATE '2025-12-01',
        'seed'
    ),
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee52',
        '22222222-2222-4222-8222-222222222222',
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee5',
        'FAMILY_HISTORY_BREAST',
        'Histórico familiar sintético na UES',
        DATE '2026-07-15',
        'seed'
    );

INSERT INTO diagnostic_report (id, organization_id, patient_id, modality, birads, summary, observed_on, created_by)
VALUES
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee43',
        '11111111-1111-4111-8111-111111111111',
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4',
        'MAMMOGRAPHY',
        4,
        'Laudo sintético para jornada com atraso. Não é exame real.',
        DATE '2025-12-20',
        'seed'
    ),
    (
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee53',
        '22222222-2222-4222-8222-222222222222',
        'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee5',
        'MAMMOGRAPHY',
        3,
        'Laudo sintético da UES. Não é exame real.',
        DATE '2026-07-22',
        'seed'
    );

INSERT INTO clinical_timeline_event (id, organization_id, patient_id, event_type, event_date, title, detail, source_record_id, source_system)
VALUES
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee61', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee2',
     'REGISTRATION', DATE '2026-08-01', 'Participante sintético registrado', 'SYN-INCOMP — jornada incompleta de propósito', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee2', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee62', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee3',
     'REGISTRATION', DATE '2026-07-01', 'Participante sintético registrado', 'SYN-OOD — idade fora da distribuição do dummy', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee3', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee63', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee3',
     'SYMPTOM', DATE '2026-07-01', 'Sintoma: Nódulo sintético (jornada OOD)', 'BREAST_LUMP', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee31', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee64', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4',
     'REGISTRATION', DATE '2025-12-01', 'Participante sintético registrado', 'SYN-DELAY — atraso deliberado', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee65', '11111111-1111-4111-8111-111111111111', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee4',
     'SYMPTOM', DATE '2025-12-01', 'Sintoma: Nódulo sintético com atraso deliberado na jornada', 'BREAST_LUMP', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee41', 'SEED'),
    ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeee66', '22222222-2222-4222-8222-222222222222', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee5',
     'REGISTRATION', DATE '2026-07-15', 'Participante sintético registrado', 'SYN-UES01 — isolamento entre organizações', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee5', 'SEED');
