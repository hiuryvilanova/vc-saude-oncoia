package br.vcsaude.oncoia.core.identity;

import java.util.List;
import java.util.UUID;

public record MeResponse(
        String subject,
        String username,
        List<String> roles,
        UUID selectedOrganizationId,
        List<OrganizationResponse> organizations) {
}
