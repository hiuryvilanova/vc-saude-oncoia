package br.vcsaude.oncoia.core.shared.storage;

import java.util.Optional;
import java.util.UUID;

public interface ObjectStorage {

    boolean enabled();

    String putKnowledgeText(UUID organizationId, UUID documentId, UUID versionId, String bodyText);

    Optional<String> getText(String objectKey);
}
