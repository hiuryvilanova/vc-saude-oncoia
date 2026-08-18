package br.vcsaude.oncoia.core.modelgov;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "model_registry")
public class ModelRegistryEntity {

    @Id
    private UUID id;

    @Column(name = "model_key", nullable = false)
    private String modelKey;

    @Column(nullable = false)
    private String name;

    @Column(name = "cancer_type", nullable = false)
    private String cancerType;

    @Column(nullable = false)
    private String status;

    @OneToMany(mappedBy = "model", fetch = jakarta.persistence.FetchType.EAGER)
    @jakarta.persistence.OrderBy("version ASC")
    private List<ModelVersionEntity> versions = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public String getModelKey() {
        return modelKey;
    }

    public String getName() {
        return name;
    }

    public String getCancerType() {
        return cancerType;
    }

    public String getStatus() {
        return status;
    }

    public List<ModelVersionEntity> getVersions() {
        return versions;
    }
}

@Entity
@Table(name = "model_version")
class ModelVersionEntity {

    @Id
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private ModelRegistryEntity model;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false)
    private String outcome;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private boolean demo = true;

    @Column(name = "card_path")
    private String cardPath;

    String getVersion() {
        return version;
    }

    String getOutcome() {
        return outcome;
    }

    String getStatus() {
        return status;
    }

    boolean isDemo() {
        return demo;
    }

    String getCardPath() {
        return cardPath;
    }
}
