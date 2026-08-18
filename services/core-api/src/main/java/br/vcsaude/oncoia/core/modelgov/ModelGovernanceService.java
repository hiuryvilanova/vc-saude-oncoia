package br.vcsaude.oncoia.core.modelgov;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModelGovernanceService {

    static final String DEFAULT_DEMO_MODEL = "breast-research-dummy:0.1.0-demo";

    private static final String DISCLAIMER =
            "Registro demonstrativo. Nenhum modelo desta lista é clínico nem evidência de validação.";

    private final ModelRegistryRepository models;

    public ModelGovernanceService(ModelRegistryRepository models) {
        this.models = models;
    }

    @Transactional(readOnly = true)
    public List<ModelCardResponse> list() {
        return models.findAll().stream().map(this::toCard).toList();
    }

    @Transactional(readOnly = true)
    public String defaultDemoModelLabel() {
        return models.findAll().stream()
                .filter(model -> "breast-research-dummy".equals(model.getModelKey()))
                .flatMap(model -> model.getVersions().stream().map(version -> model.getModelKey() + ":" + version.getVersion()))
                .findFirst()
                .orElse(DEFAULT_DEMO_MODEL);
    }

    private ModelCardResponse toCard(ModelRegistryEntity entity) {
        return new ModelCardResponse(
                entity.getId(),
                entity.getModelKey(),
                entity.getName(),
                entity.getCancerType(),
                entity.getStatus(),
                DISCLAIMER,
                entity.getVersions().stream()
                        .map(version -> new ModelCardResponse.VersionView(
                                version.getVersion(),
                                version.getOutcome(),
                                version.getStatus(),
                                version.isDemo(),
                                version.getCardPath()))
                        .toList());
    }
}
