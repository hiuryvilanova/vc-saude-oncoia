# Worker de ingestão (Fase 5)

Valida CSV/JSON/FHIR sintéticos. A persistência e o RLS ficam na Core API (`POST /api/v1/imports`).

DICOM **não** é gravado no PostgreSQL.
