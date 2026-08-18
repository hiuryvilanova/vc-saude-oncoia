# Resposta a incidentes

1. Conter (revogar sessão, desativar cliente, isolar tenant se necessário).
2. Registrar `SecurityEvent` sem PII excessiva.
3. Notificar encarregado/DPO se houver dados pessoais (Fase 6+).
4. Preservar auditoria.
5. Corrigir causa raiz.
6. Revisar este runbook.

No demo local: `make stop`, rotacionar senhas do `.env`, `make reset` se o laboratório foi contaminado apenas com sintéticos.
