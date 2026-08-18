package br.vcsaude.oncoia.core.identity;

import java.util.List;
import java.util.UUID;

public record OrganizationResponse(UUID id, String name, String slug, String status) {
}
