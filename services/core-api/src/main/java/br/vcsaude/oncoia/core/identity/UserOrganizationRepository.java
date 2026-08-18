package br.vcsaude.oncoia.core.identity;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserOrganizationRepository extends JpaRepository<UserOrganizationEntity, UUID> {

    List<UserOrganizationEntity> findByUserIdAndStatus(UUID userId, String status);

    boolean existsByUserIdAndOrganizationIdAndStatus(UUID userId, UUID organizationId, String status);
}
