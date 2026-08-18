package br.vcsaude.oncoia.core.identity;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccountEntity, UUID> {

    Optional<UserAccountEntity> findByIdpSubject(String idpSubject);

    Optional<UserAccountEntity> findByUsername(String username);
}
