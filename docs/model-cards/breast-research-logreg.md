# Model card — breast-research-logreg 0.1.0-demo

**Status:** demonstrativo. **Não é modelo clínico.**

| Campo | Valor |
|---|---|
| model_id | breast-research-logreg |
| versão | 0.1.0-demo |
| tipo | Regressão logística treinada no startup com seed fixo |
| câncer | Mama |
| desfecho | Rótulos derivados da heurística dummy + ruído, em dados sintéticos |
| dataset | 400 linhas sintéticas geradas em memória |
| métricas | Não há AUROC/AUPRC/calibração como evidência clínica. Não inventar. |

O dummy permanece o padrão da avaliação. Este baseline é opcional (`modelKey=breast-research-logreg`).

Texto obrigatório:

> Modelo demonstrativo executado com dados sintéticos. Nenhuma conclusão clínica pode ser obtida a partir deste resultado.
