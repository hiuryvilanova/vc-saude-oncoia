package br.vcsaude.oncoia.core.identity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record SelectOrganizationRequest(@NotNull UUID organizationId) {
}
