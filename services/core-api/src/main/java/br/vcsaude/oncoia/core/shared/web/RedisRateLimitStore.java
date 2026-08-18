package br.vcsaude.oncoia.core.shared.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;

public class RedisRateLimitStore implements RateLimitStore, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(RedisRateLimitStore.class);

    private final RedisClient client;
    private final StatefulRedisConnection<String, String> connection;
    private final InMemoryRateLimitStore fallback = new InMemoryRateLimitStore();

    public RedisRateLimitStore(String redisUrl) {
        this.client = RedisClient.create(redisUrl);
        this.connection = client.connect();
    }

    @Override
    public boolean tryAcquire(String bucket, int requestsPerMinute) {
        try {
            String key = "oncoia:rl:" + bucket + ":" + (System.currentTimeMillis() / 60_000);
            RedisCommands<String, String> commands = connection.sync();
            Long count = commands.incr(key);
            if (count != null && count == 1L) {
                commands.expire(key, 90);
            }
            return count != null && count <= requestsPerMinute;
        } catch (RuntimeException ex) {
            log.warn("Redis indisponível para rate limit; usando janela em memória.");
            return fallback.tryAcquire(bucket, requestsPerMinute);
        }
    }

    @Override
    public void close() {
        connection.close();
        client.shutdown();
    }
}
