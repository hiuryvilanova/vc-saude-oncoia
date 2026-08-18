package br.vcsaude.oncoia.core.timeline;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TimelineEventRepository extends JpaRepository<TimelineEventEntity, UUID> {

    List<TimelineEventEntity> findByOrganizationIdAndPatientIdOrderByEventDateAsc(UUID organizationId, UUID patientId);

    List<TimelineEventEntity> findByOrganizationIdAndPatientIdInOrderByEventDateAsc(
            UUID organizationId, Collection<UUID> patientIds);
}
