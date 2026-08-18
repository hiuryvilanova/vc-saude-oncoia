package br.vcsaude.oncoia.core.queue;

import java.util.UUID;

public record QueueResponse(UUID id, String name, String cancerType) {
}
