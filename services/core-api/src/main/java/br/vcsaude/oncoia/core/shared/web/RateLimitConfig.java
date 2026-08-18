package br.vcsaude.oncoia.core.shared.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimitConfig {

    @Bean
    RateLimitStore rateLimitStore(@Value("${oncoia.redis.url:}") String redisUrl) {
        if (redisUrl == null || redisUrl.isBlank()) {
            return new InMemoryRateLimitStore();
        }
        return new RedisRateLimitStore(redisUrl);
    }
}
