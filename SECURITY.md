# SECURITY

Relato de vulnerabilidades: abra um issue privado ou envie mensagem ao responsável da proposta ([Hiury Vilanova](https://www.linkedin.com/in/hiuryvilanova/)). Não abra issue público com exploit ou dados sensíveis.

Este repositório trata de pesquisa em saúde. Qualquer falha de isolamento entre organizações, vazamento em log ou bypass de autorização é **crítica**.

## Regras permanentes

- Segredos nunca entram no Git.
- Autorização é sempre no backend.
- Ambiente de demonstração usa apenas dados sintéticos.
- Não registrar CPF, nome completo, prontuário, laudo integral, senhas, tokens ou chaves.
- Não enviar dados pessoais a provedores externos não autorizados.
- Não apresentar o software como aprovado por autoridade regulatória.

Detalhes: [docs/security/THREAT-MODEL.md](docs/security/THREAT-MODEL.md), [docs/privacy/PRIVACY.md](docs/privacy/PRIVACY.md), [docs/security/SECURITY.md](docs/security/SECURITY.md).
