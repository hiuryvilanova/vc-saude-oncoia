package br.vcsaude.oncoia.core.research;

import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "research_cohort_member")
public class ResearchCohortMemberEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "cohort_id", nullable = false)
    private UUID cohortId;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "birth_year")
    private Integer birthYear;

    private String sex;

    public static ResearchCohortMemberEntity of(
            UUID organizationId, UUID cohortId, UUID patientId, Integer birthYear, String sex) {
        ResearchCohortMemberEntity entity = new ResearchCohortMemberEntity();
        entity.id = Ids.v7();
        entity.organizationId = organizationId;
        entity.cohortId = cohortId;
        entity.patientId = patientId;
        entity.birthYear = birthYear;
        entity.sex = sex;
        return entity;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public Integer getBirthYear() {
        return birthYear;
    }

    public String getSex() {
        return sex;
    }
}
