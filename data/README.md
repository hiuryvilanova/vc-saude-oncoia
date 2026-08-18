# Dados sintéticos

# Dados sintéticos

Somente gerador e fixtures fictícios. Flyway V2–V7 carrega organizações, filas, política, modelos e protocolos.

```bash
python data/synthetic/generate_participants.py
```

Todo registro de participante leva:

```json
{
  "synthetic": true,
  "source": "VC_SAUDE_ONCOIA_SYNTHETIC_GENERATOR",
  "generatorVersion": "1.0.0"
}
```

Não copiar casos identificáveis de pessoas reais.
