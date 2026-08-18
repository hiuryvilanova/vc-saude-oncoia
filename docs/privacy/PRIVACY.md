# Privacidade e LGPD

Status: **documento de desenho**. Não substitui RIPD, contrato de encarregado nem parecer jurídico. Uso de dados reais permanece bloqueado (Fases 6–7 reais). O ensaio sintético das Fases 6–7 não altera essa regra.

## Finalidade declarada (demonstração)

Operar um laboratório de pesquisa com **dados sintéticos** para estudar organização de jornada, estimativa de risco previamente definido, priorização com revisão humana e recuperação de evidências.

Não há finalidade assistencial nesta versão.

## Base legal (dados reais — pendência)

Não inventada. O jurídico institucional e o DPO devem definir base legal, encarregado, operadores e subprocessadores antes de qualquer importação real.

## Papéis (quando existirem dados pessoais)

| Papel | Candidato típico |
|---|---|
| Controlador | Instituição de saúde ou pesquisa parceira |
| Operador | Equipe técnica da plataforma, sob contrato |
| Encarregado | Indicado pela instituição |
| Comitê | Clínico-científico e ética em pesquisa |

## Minimização

Coletar apenas o necessário ao protocolo. No demo: idade aproximada, sexo, unidade, sintomas, fatores, laudos sintéticos. Sem CPF real, endereço, telefone ou foto.

## Direitos do titular

Aplicáveis apenas quando houver dados pessoais. O software deve, no futuro, suportar acesso, correção, limitação e eliminação controlada sem apagar a auditoria de forma antijurídica. **Não implementado para dados reais.**

## Compartilhamento

Proibido entre organizações. Proibido enviar PII a LLM/embeddings não autorizados. RAG de protocolos usa documentos institucionais aprovados, não prontuários.

## Retenção (demo)

Dados sintéticos podem ser apagados com `make reset`. Política de retenção clínica real é pendência do controlador.

## Inventário inicial (demo)

Participante sintético, eventos de jornada, snapshots, predições, revisões, filas, usuários do IdP local, trilhas de auditoria (sem PII direta).

RIPD, registro de operações e subprocessadores AWS serão preenchidos no piloto institucional, não neste repositório público de demonstração.
