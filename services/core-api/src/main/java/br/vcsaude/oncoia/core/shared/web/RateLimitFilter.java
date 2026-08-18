package br.vcsaude.oncoia.core.shared.web;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.vcsaude.oncoia.core.shared.security.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final int requestsPerMinute;
    private final RateLimitStore store;

    public RateLimitFilter(
            @Value("${oncoia.rate-limit.requests-per-minute:120}") int requestsPerMinute,
            RateLimitStore store) {
        this.requestsPerMinute = requestsPerMinute;
        this.store = store;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator") || path.startsWith("/swagger") || path.startsWith("/api/docs");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String actor = TenantContext.actor() == null ? request.getRemoteAddr() : TenantContext.actor();
        String org = TenantContext.organizationId() == null ? "-" : TenantContext.organizationId().toString();
        if (!store.tryAcquire(org + ":" + actor, requestsPerMinute)) {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.getWriter().write("{\"title\":\"rate-limit\",\"detail\":\"Limite de requisições excedido.\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
