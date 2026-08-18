package br.vcsaude.oncoia.core.shared.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObjectStorageConfig {

    @Bean
    ObjectStorage objectStorage(
            @Value("${oncoia.object-storage.mode:db}") String mode,
            @Value("${oncoia.s3.endpoint:}") String endpoint,
            @Value("${oncoia.s3.access-key:}") String accessKey,
            @Value("${oncoia.s3.secret-key:}") String secretKey,
            @Value("${oncoia.s3.bucket:oncoia-knowledge}") String bucket) {
        if (!"s3".equalsIgnoreCase(mode) || endpoint == null || endpoint.isBlank()) {
            return new NoopObjectStorage();
        }
        return new MinioObjectStorage(endpoint, accessKey, secretKey, bucket);
    }
}
