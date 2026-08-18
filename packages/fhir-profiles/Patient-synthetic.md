# Patient sintético (FHIR R4) — demo

Não é perfil normativo. Tag obrigatória:

```json
{
  "system": "https://oncoia.local/synthetic",
  "code": "synthetic"
}
```

Minimização: `birthDate` só com o ano. Sem CPF, endereço, telefone ou nome real.

Export: `GET /api/v1/patients/{id}/fhir`
Import: `POST /api/v1/imports` com `format=FHIR` (Patient ou Bundle).
