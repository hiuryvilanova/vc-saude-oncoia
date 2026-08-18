# Perfis FHIR — recorte sintético

Versão FHIR do demo: **R4 (4.0.1)**. Não é perfil normativo de produção. Qualquer acordo com parceiro vira ADR próprio.

## Pacote

| Arquivo | Uso |
|---|---|
| `StructureDefinition-OncoiaPatientSynthetic.json` | Restrições do Patient de demonstração |
| `Patient-synthetic-example.json` | Exemplo válido do perfil |
| `Patient-synthetic.md` | Regras em prosa |

## Regras obrigatórias

- Tag `https://oncoia.local/synthetic` / `synthetic`
- Identificador único: `urn:oncoia:pseudonym`
- `birthDate` só com o ano
- Sem CPF, endereço, telefone, foto ou nome real
- Extensão `source-system` para proveniência

## API

- Export: `GET /api/v1/patients/{id}/fhir`
- Import: `POST /api/v1/imports` com `format=FHIR` (Patient ou Bundle)

O mapper Java (`PatientFhirMapper`) é a implementação deste perfil no demo.
