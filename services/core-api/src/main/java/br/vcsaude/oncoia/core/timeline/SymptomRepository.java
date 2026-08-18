package br.vcsaude.oncoia.core.timeline;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SymptomRepository extends JpaRepository<SymptomEntity, UUID> {

    List<SymptomEntity> findByOrganizationIdAndPatientId(UUID organizationId, UUID patientId);

    List<SymptomEntity> findByOrganizationIdAndPatientIdIn(UUID organizationId, Collection<UUID> patientIds);
}
