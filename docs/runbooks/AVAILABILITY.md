# Disponibilidade 24h/7

O VC Saúde OncoIA, em ambiente institucional, deve permanecer utilizável de forma contínua. Isso **não** é o mesmo que deixar o Docker Compose ligado no notebook.

---

## O que o laboratório local garante

No computador de desenvolvimento, os serviços do Compose usam `restart: unless-stopped`: se um contêiner cair, o Docker sobe de novo. Volumes de Postgres e MinIO persistem.

Isso **não** sobrevive a:

- o Windows dormir, hibernar ou desligar
- o Docker Desktop parar
- atualização do host
- falha de disco ou de energia

Para o demo local “ficar no ar” neste PC: desligue suspensão, marque o Docker Desktop para iniciar com o Windows e não execute `docker compose down`.

---

## O que 24h/7 institucional exige

Conforme ADR-0009 e ADR-0014 (ECS Fargate, sem Kubernetes no piloto):

| Peça | Papel |
|---|---|
| Duas zonas de disponibilidade | Queda de uma AZ não apaga o serviço |
| ALB + pelo menos 2 tarefas da API e da web | Reinício sem janela longa |
| RDS PostgreSQL com backup e, quando houver orçamento, Multi-AZ | Dados não morrem com um nó |
| Keycloak gerenciado ou IdP institucional | Login não depende de um `start-dev` |
| Health, readiness e alerta | Alguém é avisado antes do usuário |
| Runbook de incidente e restore | Queda vira procedimento, não improviso |

`terraform apply` com Multi-AZ, NAT e Fargate 24h **gera custo**. Permanece desligado até existir conta AWS, orçamento e responsável operacional. Não ligue flags caras neste repositório sem isso.

---

## Saúde agora (Compose)

| Serviço | Checagem |
|---|---|
| web | `http://localhost:4200/healthz` |
| core-api | `http://localhost:8080/actuator/health` |
| ml / rag / worker | `:8090` / `:8091` / `:8092` `/health` |
| Keycloak | `http://localhost:8081` |

```bash
docker compose ps
docker compose up -d
```

Não use `docker compose down -v` em ambiente que precise preservar dados.
