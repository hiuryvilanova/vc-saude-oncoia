package br.vcsaude.oncoia.core.assessment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskAssessmentRepository extends JpaRepository<RiskAssessmentEntity, UUID> {

    List<RiskAssessmentEntity> findByOrganizationIdAndPatientIdOrderByCreatedAtDesc(UUID organizationId, UUID patientId);

    Optional<RiskAssessmentEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);

    long countByOrganizationIdAndStatusIn(UUID organizationId, java.util.Collection<String> statuses);
}
