package br.vcsaude.oncoia.core.timeline;

import java.time.LocalDate;
import java.util.UUID;

public record TimelineEventResponse(UUID id, String eventType, LocalDate eventDate, String title, String detail) {
}
