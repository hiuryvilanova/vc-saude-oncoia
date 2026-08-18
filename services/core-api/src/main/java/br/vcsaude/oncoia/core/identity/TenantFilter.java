package br.vcsaude.oncoia.core.identity;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.vcsaude.oncoia.core.shared.security.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class TenantFilter extends OncePerRequestFilter {

    public static final String ORG_HEADER = "X-Organization-Id";

    private final IdentityService identityService;

    public TenantFilter(IdentityService identityService) {
        this.identityService = identityService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator") || path.startsWith("/swagger") || path.startsWith("/api/docs")
                || path.startsWith("/v3/api-docs");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            if (authentication instanceof JwtAuthenticationToken jwtAuth && jwtAuth.getPrincipal() instanceof Jwt jwt) {
                List<String> roles = IdentityService.roleNames(jwtAuth.getAuthorities());
                UserAccountEntity user = identityService.upsertFromJwt(jwt, roles);
                UUID org = resolveOrganization(request, user);
                String actor = user.getUsername();
                String correlation = MDC.get("correlationId");
                TenantContext.set(org, actor, correlation);
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private UUID resolveOrganization(HttpServletRequest request, UserAccountEntity user) {
        String header = request.getHeader(ORG_HEADER);
        if (header != null && !header.isBlank()) {
            try {
                UUID requested = UUID.fromString(header);
                if (!identityService.belongsTo(user, requested)) {
                    return user.getSelectedOrganizationId();
                }
                return requested;
            } catch (IllegalArgumentException ex) {
                return user.getSelectedOrganizationId();
            }
        }
        return user.getSelectedOrganizationId();
    }
}
