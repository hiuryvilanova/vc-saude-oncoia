package br.vcsaude.oncoia.core.identity;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.shared.domain.DomainException;
import br.vcsaude.oncoia.core.shared.domain.Roles;

@Service
public class IdentityService {

    static final UUID HMS = UUID.fromString("11111111-1111-4111-8111-111111111111");
    static final UUID UES = UUID.fromString("22222222-2222-4222-8222-222222222222");

    private final UserAccountRepository users;
    private final UserOrganizationRepository memberships;
    private final OrganizationRepository organizations;

    public IdentityService(
            UserAccountRepository users,
            UserOrganizationRepository memberships,
            OrganizationRepository organizations) {
        this.users = users;
        this.memberships = memberships;
        this.organizations = organizations;
    }

    @Transactional
    public MeResponse me(Jwt jwt, List<String> roles) {
        UserAccountEntity user = upsertFromJwt(jwt, roles);
        return new MeResponse(
                jwt.getSubject(),
                user.getUsername(),
                roles,
                user.getSelectedOrganizationId(),
                organizationsOf(user));
    }

    @Transactional
    public OrganizationResponse selectOrganization(Jwt jwt, List<String> roles, UUID organizationId) {
        return select(upsertFromJwt(jwt, roles), organizationId);
    }

    @Transactional
    public UserAccountEntity upsertFromJwt(Jwt jwt, List<String> roles) {
        String subject = firstNonBlank(
                jwt.getSubject(),
                jwt.getClaimAsString("sub"),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email"));
        if (subject == null || "unknown".equals(subject)) {
            throw DomainException.badRequest("missing-subject", "O token não contém identificador de usuário.");
        }
        String username = firstNonBlank(jwt.getClaimAsString("preferred_username"), subject);
        String email = jwt.getClaimAsString("email");
        UserAccountEntity user = users.findByIdpSubject(subject)
                .orElseGet(() -> users.save(UserAccountEntity.create(subject, username, email)));
        if (memberships.findByUserIdAndStatus(user.getId(), "ACTIVE").isEmpty()) {
            provisionDemoMemberships(user, roles);
        }
        return user;
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> organizationsOf(UserAccountEntity user) {
        return memberships.findByUserIdAndStatus(user.getId(), "ACTIVE").stream()
                .map(UserOrganizationEntity::getOrganizationId)
                .distinct()
                .map(id -> organizations.findById(id).orElseThrow())
                .map(org -> new OrganizationResponse(org.getId(), org.getName(), org.getSlug(), org.getStatus()))
                .toList();
    }

    @Transactional
    public OrganizationResponse select(UserAccountEntity user, UUID organizationId) {
        boolean allowed = memberships.existsByUserIdAndOrganizationIdAndStatus(user.getId(), organizationId, "ACTIVE");
        if (!allowed) {
            throw DomainException.forbidden("Usuário não pertence à organização informada.");
        }
        user.setSelectedOrganizationId(organizationId);
        users.save(user);
        OrganizationEntity org = organizations.findById(organizationId).orElseThrow();
        return new OrganizationResponse(org.getId(), org.getName(), org.getSlug(), org.getStatus());
    }

    public boolean belongsTo(UserAccountEntity user, UUID organizationId) {
        return memberships.existsByUserIdAndOrganizationIdAndStatus(user.getId(), organizationId, "ACTIVE");
    }

    private void provisionDemoMemberships(UserAccountEntity user, List<String> roles) {
        List<String> normalized = roles.stream()
                .map(value -> value.replace("ROLE_", ""))
                .filter(value -> !value.isBlank())
                .distinct()
                .toList();
        String primary = normalized.isEmpty() ? Roles.CLINICAL_REVIEWER : normalized.getFirst();
        memberships.save(UserOrganizationEntity.bind(user.getId(), HMS, primary));
        boolean crossTenant = normalized.stream().anyMatch(role ->
                Roles.SYSTEM_ADMIN.equals(role) || Roles.AUDITOR.equals(role) || Roles.RESEARCHER.equals(role));
        if (crossTenant) {
            memberships.save(UserOrganizationEntity.bind(user.getId(), UES, primary));
        }
        if (user.getSelectedOrganizationId() == null) {
            user.setSelectedOrganizationId(HMS);
            users.save(user);
        }
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return "unknown";
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "unknown";
    }

    public static List<String> roleNames(java.util.Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream().map(GrantedAuthority::getAuthority).toList();
    }
}
