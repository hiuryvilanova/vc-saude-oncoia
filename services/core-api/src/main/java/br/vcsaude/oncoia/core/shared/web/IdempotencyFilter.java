package br.vcsaude.oncoia.core.shared.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import br.vcsaude.oncoia.core.shared.security.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class IdempotencyFilter extends OncePerRequestFilter {

    public static final String HEADER = "Idempotency-Key";

    private final IdempotencyKeyRepository keys;

    public IdempotencyFilter(IdempotencyKeyRepository keys) {
        this.keys = keys;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equalsIgnoreCase(request.getMethod())
                || request.getHeader(HEADER) == null
                || request.getHeader(HEADER).isBlank();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        ContentCachingRequestWrapper cachedRequest = request instanceof ContentCachingRequestWrapper wrapped
                ? wrapped
                : new ContentCachingRequestWrapper(request, 1_048_576);
        cachedRequest.getInputStream().readAllBytes();

        UUID org = TenantContext.organizationId();
        String actor = Optional.ofNullable(TenantContext.actor()).orElse("anonymous");
        String key = cachedRequest.getHeader(HEADER);
        String hash = hash(cachedRequest.getMethod(), cachedRequest.getRequestURI(), cachedRequest.getContentAsByteArray());
        if (org != null) {
            Optional<IdempotencyKeyEntity> stored = keys.findByOrganizationIdAndActorAndIdemKey(org, actor, key);
            if (stored.isPresent() && stored.get().expired()) {
                keys.delete(stored.get());
                stored = Optional.empty();
            }
            Optional<IdempotencyKeyEntity> existing = stored;
            if (existing.isPresent()) {
                if (!existing.get().getRequestHash().equals(hash)) {
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                    response.getWriter().write(
                            "{\"title\":\"conflict\",\"detail\":\"Idempotency-Key já foi usada com outro corpo.\"}");
                    return;
                }
                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(existing.get().getResponseBody());
                return;
            }
        }

        ContentCachingResponseWrapper cachedResponse = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(cachedRequest, cachedResponse);
        if (org != null && cachedResponse.getStatus() >= 200 && cachedResponse.getStatus() < 300) {
            String body = new String(cachedResponse.getContentAsByteArray(), StandardCharsets.UTF_8);
            keys.save(IdempotencyKeyEntity.of(org, actor, key, hash, body.isBlank() ? "{}" : body));
        }
        cachedResponse.copyBodyToResponse();
    }

    static String hash(String method, String uri, byte[] body) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(method.getBytes(StandardCharsets.UTF_8));
            digest.update(uri.getBytes(StandardCharsets.UTF_8));
            digest.update(body);
            return HexFormat.of().formatHex(digest.digest());
        } catch (Exception ex) {
            throw new IllegalStateException("Não foi possível calcular o hash de idempotência.", ex);
        }
    }
}
