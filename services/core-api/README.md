# Core API

Núcleo transacional Java 21 / Spring Boot 4.1. Monólito modular.

```bash
./mvnw test
./mvnw spring-boot:run
```

Em Docker Compose o profile `docker` valida JWT do Keycloak e chama o `ml-service`.
Testes usam o dummy **in-process** e Testcontainers PostgreSQL.

Não retorna entidades JPA. Não calcula risco com LLM.
