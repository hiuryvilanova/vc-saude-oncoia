package br.vcsaude.oncoia.core.timeline;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskFactorRepository extends JpaRepository<RiskFactorEntity, UUID> {

    List<RiskFactorEntity> findByOrganizationIdAndPatientId(UUID organizationId, UUID patientId);

    List<RiskFactorEntity> findByOrganizationIdAndPatientIdIn(UUID organizationId, Collection<UUID> patientIds);
}
