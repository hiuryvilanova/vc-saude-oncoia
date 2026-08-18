package br.vcsaude.oncoia.core.queue;

import java.time.Instant;
import java.util.UUID;

public record QueueEntryResponse(
        UUID id,
        UUID patientId,
        UUID assessmentId,
        String suggestedPriority,
        String finalPriority,
        String status,
        String justification,
        Instant enteredAt) {
}
