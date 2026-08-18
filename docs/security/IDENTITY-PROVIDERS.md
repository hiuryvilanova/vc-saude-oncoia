# Login com Google e Microsoft

O browser autentica só no Keycloak (OIDC + PKCE). A tela da aplicação e o formulário de credenciais usam o tema `oncoia` (acesso centralizado). Google e Microsoft entram como **Identity Brokers**. A Core API continua validando o JWT do realm `oncoia`.

Sem `GOOGLE_CLIENT_ID` / `MICROSOFT_CLIENT_ID` no `.env`, só o login local aparece. O script `infra/docker/keycloak/configure-idps.sh` liga ou desliga os IdPs no realm já importado.

## Redirect URIs (obrigatórios)

Cadastre exatamente:

| Provedor | URI de redirecionamento |
|---|---|
| Google | `http://localhost:8081/realms/oncoia/broker/google/endpoint` |
| Microsoft | `http://localhost:8081/realms/oncoia/broker/microsoft/endpoint` |

Não use `http://localhost:4200` como redirect do Google/Azure — o retorno é no Keycloak.

Origem JavaScript autorizada (Google): `http://localhost:8081`.

## Google Cloud

1. APIs e serviços → Tela de consentimento OAuth (tipo Externo no laboratório; publique ou adicione usuários de teste).
2. Credenciais → ID do cliente OAuth → Aplicativo da Web.
3. Copie o ID e o segredo para o `.env`:

```env
GOOGLE_CLIENT_ID=....apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=...
```

## Microsoft Entra ID

1. Azure Portal → Registros de aplicativo → Novo registro.
2. Tipos de conta: contas pessoais e corporativas (`common`) ou só o tenant.
3. Plataforma Web → URI de redirecionamento da tabela acima.
4. Certificados e segredos → Novo segredo do cliente.
5. Permissões: `openid`, `profile`, `email` (Microsoft Graph `User.Read` se o Entra pedir).

```env
MICROSOFT_CLIENT_ID=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
MICROSOFT_CLIENT_SECRET=...
MICROSOFT_TENANT_ID=common
```

`common` aceita conta pessoal e corporativa. Use o GUID do tenant para restringir a uma organização.

## Aplicar

```bash
docker compose up -d keycloak-idp core-api web
```

O primeiro login federado cria o usuário no Keycloak e o espelho na API, com o papel de demo `RESEARCHER` (leitura de pesquisa; sem revisão clínica). Um admin do realm promove papéis depois. Não use isso como autorização de produção.

## Produção

Troque `localhost` pelos hostnames reais, HTTPS, tenant fechado, papéis mínimos e revisão do consentimento OAuth. MFA continua opcional no demo.
