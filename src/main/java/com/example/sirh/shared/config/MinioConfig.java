package com.example.sirh.shared.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO client configuration with split endpoints to support Docker setups
 * where the backend talks to MinIO via an internal hostname (e.g. {@code
 * http://minio:9000}) but the browser must reach it via a public hostname
 * (e.g. {@code http://localhost:9000}).
 *
 * Why two clients?
 *   - Presigned URLs are signed using the host header. If the backend signs
 *     using {@code minio:9000} but the browser hits {@code localhost:9000},
 *     MinIO returns SignatureDoesNotMatch. So we sign with the public URL.
 *   - Uploads happen server-to-server inside the Docker network, so they
 *     must use the internal URL.
 *
 * If {@code minio.public-url} is not set, the public client falls back to
 * the same internal endpoint — preserving backward compatibility with
 * single-endpoint deployments.
 */
@Configuration
public class MinioConfig {

    /** Internal endpoint used by the backend to upload/download objects. */
    @Value("${minio.url}")
    private String url;

    /** Public endpoint baked into presigned URLs sent to the browser. */
    @Value("${minio.public-url:${minio.url}}")
    private String publicUrl;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    /**
     * Default MinIO region. Setting it explicitly on every client prevents the
     * SDK from doing a {@code GetBucketLocation} HTTP call against the endpoint
     * just to discover the region — which would fail for the presign client
     * since its endpoint ({@code localhost:9000}) is not reachable from inside
     * the backend container.
     */
    private static final String DEFAULT_REGION = "us-east-1";

    /** Primary client used for all backend-to-MinIO operations (uploads, deletes, bucket admin). */
    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(url)
                .credentials(accessKey, secretKey)
                .region(DEFAULT_REGION)
                .build();
    }

    /**
     * Secondary client used ONLY to generate presigned URLs. Configured with
     * the public endpoint so the signature matches the host header the browser
     * will actually send. Never used for I/O — only for {@code getPresignedObjectUrl}.
     */
    @Bean
    @Qualifier("minioPresignClient")
    public MinioClient minioPresignClient() {
        return MinioClient.builder()
                .endpoint(publicUrl)
                .credentials(accessKey, secretKey)
                // Critical: without this, the SDK would try to connect to
                // {@code publicUrl} (localhost:9000) from inside the backend
                // container to look up the region — which doesn't resolve.
                .region(DEFAULT_REGION)
                .build();
    }
}
