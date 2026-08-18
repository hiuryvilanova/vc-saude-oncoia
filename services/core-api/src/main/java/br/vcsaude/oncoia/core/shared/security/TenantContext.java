package br.vcsaude.oncoia.core.shared.security;

import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<UUID> ORGANIZATION = new ThreadLocal<>();
    private static final ThreadLocal<String> ACTOR = new ThreadLocal<>();
    private static final ThreadLocal<String> CORRELATION = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID organizationId, String actor, String correlationId) {
        ORGANIZATION.set(organizationId);
        ACTOR.set(actor);
        CORRELATION.set(correlationId);
    }

    public static UUID organizationId() {
        return ORGANIZATION.get();
    }

    public static UUID requireOrganizationId() {
        UUID id = ORGANIZATION.get();
        if (id == null) {
            throw br.vcsaude.oncoia.core.shared.domain.DomainException.badRequest(
                    "organization-required",
                    "Selecione uma organização antes de continuar.");
        }
        return id;
    }

    public static String actor() {
        return ACTOR.get();
    }

    public static String correlationId() {
        return CORRELATION.get();
    }

    public static void clear() {
        ORGANIZATION.remove();
        ACTOR.remove();
        CORRELATION.remove();
    }
}
