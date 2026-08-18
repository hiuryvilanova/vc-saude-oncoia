package br.vcsaude.oncoia.core.shared.storage;

import java.util.Optional;
import java.util.UUID;

public class NoopObjectStorage implements ObjectStorage {

    @Override
    public boolean enabled() {
        return false;
    }

    @Override
    public String putKnowledgeText(UUID organizationId, UUID documentId, UUID versionId, String bodyText) {
        return null;
    }

    @Override
    public Optional<String> getText(String objectKey) {
        return Optional.empty();
    }
}
