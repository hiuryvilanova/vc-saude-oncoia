package br.vcsaude.oncoia.core.identity;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.vcsaude.oncoia.core.audit.AuditService;
import br.vcsaude.oncoia.core.shared.security.TenantContext;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/me")
@Validated
public class MeController {

    private final IdentityService identityService;
    private final AuditService auditService;

    public MeController(IdentityService identityService, AuditService auditService) {
        this.identityService = identityService;
        this.auditService = auditService;
    }

    @GetMapping
    public MeResponse me(@AuthenticationPrincipal Jwt jwt) {
        return identityService.me(jwt, currentRoles());
    }

    @GetMapping("/organizations")
    public List<OrganizationResponse> organizations(@AuthenticationPrincipal Jwt jwt) {
        return identityService.me(jwt, currentRoles()).organizations();
    }

    @PostMapping("/select-organization")
    public OrganizationResponse select(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SelectOrganizationRequest request) {
        OrganizationResponse selected = identityService.selectOrganization(jwt, currentRoles(), request.organizationId());
        auditService.record(request.organizationId(), TenantContext.actor(), "SELECT_ORGANIZATION", "Organization",
                request.organizationId(), "SUCCESS");
        return selected;
    }

    private static List<String> currentRoles() {
        return IdentityService.roleNames(SecurityContextHolder.getContext().getAuthentication().getAuthorities());
    }
}
