package br.vcsaude.oncoia.core.modelgov;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ModelRegistryRepository extends JpaRepository<ModelRegistryEntity, UUID> {
}
