package br.vcsaude.oncoia.core.queue;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.shared.domain.DomainException;
import br.vcsaude.oncoia.core.shared.security.TenantContext;

@Service
public class QueueService {

    private final ResearchQueueRepository queues;
    private final QueueEntryRepository entries;

    public QueueService(ResearchQueueRepository queues, QueueEntryRepository entries) {
        this.queues = queues;
        this.entries = entries;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','SYSTEM_ADMIN','AUDITOR','RESEARCHER')")
    public List<QueueResponse> list() {
        return queues.findByOrganizationId(TenantContext.requireOrganizationId()).stream()
                .map(item -> new QueueResponse(item.getId(), item.getName(), item.getCancerType()))
                .toList();
    }

    @Transactional(readOnly = true)
        @PreAuthorize("hasAnyRole('CLINICAL_REVIEWER','REGULATION_ANALYST','SYSTEM_ADMIN','AUDITOR','RESEARCHER')")
    public List<QueueEntryResponse> entries(UUID queueId) {
        UUID org = TenantContext.requireOrganizationId();
        boolean exists = queues.findByOrganizationId(org).stream().anyMatch(item -> item.getId().equals(queueId));
        if (!exists) {
            throw DomainException.notFound("Fila não encontrada nesta organização.");
        }
        return entries.findByOrganizationIdAndQueueIdOrderByEnteredAtDesc(org, queueId).stream()
                .map(item -> new QueueEntryResponse(
                        item.getId(),
                        item.getPatientId(),
                        item.getAssessmentId(),
                        item.getSuggestedPriority(),
                        item.getFinalPriority(),
                        item.getStatus(),
                        item.getJustification(),
                        item.getEnteredAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public long countEntries() {
        return entries.countByOrganizationId(TenantContext.requireOrganizationId());
    }

    @Transactional
    public void enterFromReview(
            UUID assessmentId,
            UUID patientId,
            String cancerType,
            String suggestedPriority,
            String finalPriority,
            String justification) {
        UUID org = TenantContext.requireOrganizationId();
        ResearchQueueEntity queue = queues
                .findFirstByOrganizationIdAndCancerTypeAndStatus(org, cancerType, "ACTIVE")
                .orElseThrow(() -> DomainException.notFound("Fila de pesquisa não configurada."));
        entries.save(QueueEntryEntity.enter(
                org, queue.getId(), assessmentId, patientId, suggestedPriority, finalPriority, justification));
    }
}
