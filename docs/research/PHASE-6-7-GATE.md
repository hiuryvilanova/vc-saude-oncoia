# Portão das Fases 6 e 7

Dado real **não entra** neste repositório até existirem aprovações formais.

O código pode ensaiar o fluxo com **dados sintéticos**. Isso não é pesquisa clínica, não é protocolo CEP/CONEP e não libera a Fase 6–7 real.

| Fase | O que seria com dado real | Bloqueio | Ensaio sintético |
|---|---|---|---|
| 6 | Importação controlada, pseudonimização, qualidade, coorte, freeze, validação temporal/externa, equidade | CEP/CONEP, jurídico, DPO, RIPD, base legal | Protocolo, coorte, freeze, qualidade, estratos, partição temporal descritiva e dois sítios simulados na mesma org (`synthetic=true`). Sem AUROC e sem cruzar tenant. |
| 7 | Inferência invisível à assistência em fluxo real | Aprovação da Fase 6 + protocolo prospectivo | Corrida silenciosa (`visibleToCare=false`) que **não** grava na fila |

Até as aprovações:

- somente dados sintéticos;
- `realData=true` é recusado pela API;
- nenhuma fila assistencial real;
- nenhum portal do paciente;
- nenhum treino com imagem clínica real;
- avaliação silenciosa não altera prioridade nem aparece como avaliação clínica.

API: `GET /api/v1/research/gate`. Template: [RESEARCH-PROTOCOL-TEMPLATE.md](RESEARCH-PROTOCOL-TEMPLATE.md).
