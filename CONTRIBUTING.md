# Guia de contribuição

## O que este repositório é

Plataforma de **pesquisa e apoio à decisão**. Não envie código que diagnostique, prescreva, altere fila assistencial real ou treine com dados pessoais.

## Fluxo

1. Leia [README.md](README.md), [docs/STRUCTURE.md](docs/STRUCTURE.md) e os ADRs relevantes.
2. As Fases 0–5 estão no recorte sintético. O ensaio sintético das Fases 6–7 é permitido. Dados reais, CEP/CONEP, DPO e avaliação silenciosa em fluxo assistencial permanecem bloqueados.
3. Inclua testes para autorização, isolamento de organização e fluxos críticos.
4. Não commite `.env`, dumps nem documentos clínicos reais.
5. Atualize documentação e contratos na mesma mudança.

## Código

- Java: sem regra de domínio em controller; sem entidade JPA na resposta HTTP; um módulo não acessa repositório JPA de outro.
- Angular: guards não substituem o backend.
- Python ML: um módulo por tipo de câncer; dummy permanece rotulado como dummy.
- RAG: documento não aprovado não entra no índice.

## Commits

Mensagens em português ou inglês, no imperativo, explicando o *porquê*. Não usar `--no-verify`.

## Decisões

Não críticas: escolha a opção mais segura e registre ADR.  
Clínicas, jurídicas ou científicas: marque pendência; não vire regra no código.
