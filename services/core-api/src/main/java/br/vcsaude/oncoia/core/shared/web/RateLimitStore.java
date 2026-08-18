package br.vcsaude.oncoia.core.shared.web;

public interface RateLimitStore {

    boolean tryAcquire(String bucket, int requestsPerMinute);
}
