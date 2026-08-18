package br.vcsaude.oncoia.core.shared.web;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKeyEntity, UUID> {

    Optional<IdempotencyKeyEntity> findByOrganizationIdAndActorAndIdemKey(
            UUID organizationId, String actor, String idemKey);
}
