package br.vcsaude.oncoia.core.modelgov;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/models")
public class ModelGovernanceController {

    private final ModelGovernanceService models;

    public ModelGovernanceController(ModelGovernanceService models) {
        this.models = models;
    }

    @GetMapping
    public List<ModelCardResponse> list() {
        return models.list();
    }
}
