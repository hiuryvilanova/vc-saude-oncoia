package br.vcsaude.oncoia.core.timeline;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clinical_timeline_event")
public class TimelineEventEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(nullable = false)
    private String title;

    private String detail;

    @Column(name = "source_record_id")
    private UUID sourceRecordId;

    @Column(name = "source_system", nullable = false)
    private String sourceSystem = "UI";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public static TimelineEventEntity of(UUID org, UUID patientId, String type, LocalDate date, String title, String detail,
            UUID sourceId) {
        TimelineEventEntity entity = new TimelineEventEntity();
        entity.id = Ids.v7();
        entity.organizationId = org;
        entity.patientId = patientId;
        entity.eventType = type;
        entity.eventDate = date;
        entity.title = title;
        entity.detail = detail;
        entity.sourceRecordId = sourceId;
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getEventType() {
        return eventType;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public String getTitle() {
        return title;
    }

    public String getDetail() {
        return detail;
    }
}
