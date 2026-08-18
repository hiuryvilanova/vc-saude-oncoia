package br.vcsaude.oncoia.core.shared.web;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRateLimitStore implements RateLimitStore {

    private final Map<String, Deque<Long>> windows = new ConcurrentHashMap<>();

    @Override
    public boolean tryAcquire(String bucket, int requestsPerMinute) {
        long now = Instant.now().toEpochMilli();
        Deque<Long> stamps = windows.computeIfAbsent(bucket, key -> new ArrayDeque<>());
        synchronized (stamps) {
            while (!stamps.isEmpty() && now - stamps.peekFirst() > 60_000) {
                stamps.removeFirst();
            }
            if (stamps.size() >= requestsPerMinute) {
                return false;
            }
            stamps.addLast(now);
            return true;
        }
    }
}
