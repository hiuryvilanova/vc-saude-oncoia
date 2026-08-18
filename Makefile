SHELL := /bin/sh

.PHONY: setup start stop logs test test-unit test-integration lint seed reset e2e

setup:
	cp -n .env.example .env || true

start:
	docker compose up --build

stop:
	docker compose down

logs:
	docker compose logs -f --tail=200

test: test-unit test-integration

test-unit:
	cd services/ml-service && python -m pytest
	cd services/rag-service && python -m pytest
	cd services/core-api && ./mvnw -q -Dtest=BreastDummyPredictorTest,ArchitectureTest,DocumentChunkerTest,ExtractiveRagEngineTest test

test-integration:
	cd services/core-api && ./mvnw -q test

lint:
	cd services/core-api && ./mvnw -q -DskipTests validate

seed:
	@echo "O seed sintético é aplicado pelo Flyway (V2–V7). Recrie o banco com make reset se necessário."

e2e:
	cd apps/web && E2E=1 npx playwright test

reset:
	docker compose down -v
