package br.vcsaude.oncoia.core.timeline;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosticReportRepository extends JpaRepository<DiagnosticReportEntity, UUID> {

    List<DiagnosticReportEntity> findByOrganizationIdAndPatientId(UUID organizationId, UUID patientId);

    List<DiagnosticReportEntity> findByOrganizationIdAndPatientIdIn(UUID organizationId, Collection<UUID> patientIds);
}
