# Interoperabilidade

Fase 5 no recorte sintético: a Core API persiste o lote; o worker só valida.

## Princípios

Todo lote tem proveniência (`source_system`, `provenance_id`), relatório de rejeições e `synthetic=true`. DICOM não entra no PostgreSQL.

## Formatos

| Formato | Endpoint |
|---|---|
| JSON interno | `POST /api/v1/imports` (`format=JSON`) |
| CSV | `POST /api/v1/imports` (`format=CSV`) |
| FHIR R4 Patient/Bundle | `POST /api/v1/imports` (`format=FHIR`); export `GET /api/v1/patients/{id}/fhir`. Perfil: `packages/fhir-profiles` |
| DICOMweb | `GET /api/v1/dicomweb/status` — desligado; sem pixels no SQL |

## Fora de escopo agora

Integração de produção com sistemas municipais, SFTP real, webhooks públicos e Fases 6–7.
