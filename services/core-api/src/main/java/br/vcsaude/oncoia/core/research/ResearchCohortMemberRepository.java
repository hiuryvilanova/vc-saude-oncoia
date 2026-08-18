package br.vcsaude.oncoia.core.research;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchCohortMemberRepository extends JpaRepository<ResearchCohortMemberEntity, UUID> {

    List<ResearchCohortMemberEntity> findByOrganizationIdAndCohortId(UUID organizationId, UUID cohortId);
}
