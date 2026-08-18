# ML service

Serviço de inferência Python. Executa `breast-research-dummy` (padrão) e `breast-research-logreg` (opcional, treinado no startup com dados sintéticos).

```bash
pip install -r requirements.txt
pytest
uvicorn app.main:app --port 8090
```

Não usa LLM. Não é modelo clínico.
