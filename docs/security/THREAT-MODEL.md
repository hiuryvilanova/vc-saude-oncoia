# Modelo de ameaças inicial

Método: STRIDE adaptado a sistema de saúde em fase de pesquisa.  
Escopo: ambiente local de demonstração + desenho do piloto AWS.  
Dados reais: fora de escopo até a Fase 6 real (ensaio sintético 6–7 não muda isso).  
Revisão: obrigatória antes de qualquer uso assistencial (comitê clínico + segurança + DPO).

---

## Ativos

| Ativo | Impacto se comprometido |
|---|---|
| Contas de profissionais | Acesso a jornadas e avaliações |
| Isolamento entre organizações | Violação de finalidade e de sigilo |
| Snapshot de features e predições | Uso indevido como “diagnóstico” |
| Documentos da base de conhecimento | Evidência adulterada |
| Trilha de auditoria | Encobrimento |
| Segredos (client secret, DB, KMS) | Comprometimento amplo |
| Confiança clínica no software | Dano a pessoas se o produto for usado fora do posicionamento |

---

## Ameaças e controles

| ID | Ameaça | STRIDE | Controle na Fase 1–2 | Residual |
|---|---|---|---|---|
| T01 | Autenticação fraca | S | OIDC, senha forte no realm local, MFA preparado no Keycloak | MFA ainda não obrigatório no demo |
| T02 | Escalada de papel só no frontend | E | Autorização no backend por `Role` | Revisar cada endpoint novo |
| T03 | IDOR entre pacientes | I | `organization_id` + lookup do recurso | Testes de isolamento obrigatórios |
| T04 | Recuperação cruzada no RAG | I | Filtro de org + índices separados (F3) | Não implementar busca global |
| T05 | Prompt injection em documento | T | Documento = dados; nunca instrução; citação obrigatória (F3) | Avaliação contínua |
| T06 | LLM calcula risco | T | ML-service não chama LLM; contrato separado | Code review / ArchUnit |
| T07 | Uso como diagnóstico | ? | Banners, copy, model card dummy, sem velocímetro único | Treinamento de usuários |
| T08 | PII em logs | I | Denylist de campos; auditoria minimizada | Revisão de appenders |
| T09 | Secret no Git | I | `.gitignore`, secret scanning no CI | Rotação se vazar |
| T10 | Upload executável | T | Allowlist MIME (F3); antivírus quando disponível | Sem upload na F2 |
| T11 | Enumeração de IDs | I | UUID, 404 genérico, rate limit | Timing ainda possível |
| T12 | Replay de POST | T | Idempotency-Key | TTL da chave |
| T13 | Alteração da fila assistencial real | T | Fila rotulada como pesquisa; sem integração municipal | Fase 6+ |
| T14 | Treino com decisões humanas | T | Sem pipeline de feedback automático | Política de dados |
| T15 | Métrica simulada como evidência | S | Copy fixo no dummy; sem AUROC inventado na UI | Revisão de telas |
| T16 | Tenant bypass via SQL | I | Queries parametrizadas + RLS | Teste de RLS |
| T17 | Token no localStorage inseguro | I | Preferir BFF/cookie httpOnly no piloto; PKCE no demo | Endurecer na AWS |
| T18 | Dependência vulnerável | T | CI de dependency scanning | Atualização contínua |
| T19 | Modelo dummy em produção assistencial | T | Flag `synthetic` + `modelVersion` `*-demo` + bloqueio de ambiente | Governança F4/F7 |
| T20 | Exfiltração via observabilidade | I | OTel sem payloads clínicos | Amostragem |

---

## Superfície de ataque do piloto AWS (futuro)

WAF na borda, TLS, Security Groups sem RDS público, KMS, Secrets Manager, backups cifrados, budget alerts. Detalhado em `infra/terraform` quando os módulos forem preenchidos.

---

## Abuso clínico (não é STRIDE clássico)

O maior risco deste produto não é técnico: é um profissional ou gestor tratar o score demonstrativo como diagnóstico ou prioridade assistencial automática.

Mitigações: linguagem fixa na UI, ausência de “positivo/negativo para câncer”, revisão humana obrigatória, justificativa em override, e fases 6–7 bloqueadas por processo, não por um botão.

---

## Pendências que o código não resolve

- RIPD e base legal para dados reais — DPO / jurídico institucional.
- Avaliação regulatória (Anvisa / CFM / CEP-CONEP conforme o desenho do estudo) — comitê responsável.
- Critérios clínicos de limiar da política — comitê clínico-científico.

Essas pendências **não** são regras validadas.
