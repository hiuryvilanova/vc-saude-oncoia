package br.vcsaude.oncoia.core.interop;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportJobRepository extends JpaRepository<ImportJobEntity, UUID> {
}
