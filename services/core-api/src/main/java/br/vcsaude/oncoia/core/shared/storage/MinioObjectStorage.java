package br.vcsaude.oncoia.core.shared.storage;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;

public class MinioObjectStorage implements ObjectStorage {

    private static final Logger log = LoggerFactory.getLogger(MinioObjectStorage.class);

    private final String endpoint;
    private final String accessKey;
    private final String secretKey;
    private final String bucket;
    private volatile MinioClient client;

    public MinioObjectStorage(String endpoint, String accessKey, String secretKey, String bucket) {
        this.endpoint = endpoint;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.bucket = bucket;
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    public String putKnowledgeText(UUID organizationId, UUID documentId, UUID versionId, String bodyText) {
        String key = organizationId + "/knowledge/" + documentId + "/" + versionId + ".txt";
        byte[] bytes = bodyText.getBytes(StandardCharsets.UTF_8);
        try {
            MinioClient minio = client();
            minio.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                    .contentType("text/plain; charset=utf-8")
                    .build());
            return key;
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao gravar documento no object storage.", ex);
        }
    }

    @Override
    public Optional<String> getText(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return Optional.empty();
        }
        try (var stream = client().getObject(GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
            return Optional.of(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        } catch (Exception ex) {
            log.warn("Objeto {} não lido do MinIO.", objectKey);
            return Optional.empty();
        }
    }

    private MinioClient client() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    MinioClient created = MinioClient.builder()
                            .endpoint(endpoint)
                            .credentials(accessKey, secretKey)
                            .build();
                    ensureBucket(created);
                    client = created;
                }
            }
        }
        return client;
    }

    private void ensureBucket(MinioClient minio) {
        try {
            if (!minio.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                minio.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Não foi possível preparar o bucket " + bucket, ex);
        }
    }
}
