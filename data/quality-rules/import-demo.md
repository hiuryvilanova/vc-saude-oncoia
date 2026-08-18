# Regras de qualidade (demo)

Aplicadas em `POST /api/v1/imports`. Não são regras epidemiológicas.

| Código | Quando |
|---|---|
| MISSING_DISPLAY_NAME | Nome fictício ausente |
| EMPTY_PAYLOAD | Corpo vazio (worker `/v1/validate`) |
| CSV_SHAPE | CSV sem colunas reconhecíveis |
| unsupported-format | Fora de CSV, JSON, FHIR |
| invalid-json | JSON malformado |
| invalid-fhir | Recurso que não é Patient/Bundle |

Todo registro persistido leva `synthetic=true`.
