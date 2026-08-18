package br.vcsaude.oncoia.core.patient;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<PatientEntity, UUID> {

    List<PatientEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    Optional<PatientEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);

    List<PatientEntity> findByOrganizationIdAndIdIn(UUID organizationId, Collection<UUID> ids);

    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndSynthetic(UUID organizationId, boolean synthetic);
}
