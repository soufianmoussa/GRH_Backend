package com.example.sirh.shared.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig {

    /** Internal endpoint used by the backend to talk to MinIO (e.g. http://minio:9000 in Docker). */
    @Value("${minio.url}")
    private String url;

    /**
     * Public endpoint baked into presigned URLs sent to the browser.
     * Defaults to {@code minio.url} if not set, so existing deployments
     * keep working. In a Docker setup, set MINIO_PUBLIC_URL=http://localhost:9000.
     */
    @Value("${minio.public-url:${minio.url}}")
    private String publicUrl;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(url)
                .credentials(accessKey, secretKey)
                .build();
    }

    /** Exposed for the storage service so it can rewrite presigned URLs to the public host. */
    @Bean
    public MinioPublicEndpoint minioPublicEndpoint() {
        return new MinioPublicEndpoint(url, publicUrl);
    }

    /** Holds the two endpoints so callers can rewrite presigned URLs without re-parsing config. */
    public static class MinioPublicEndpoint {
        private final String internalUrl;
        private final String publicUrl;

        public MinioPublicEndpoint(String internalUrl, String publicUrl) {
            this.internalUrl = stripTrailingSlash(internalUrl);
            this.publicUrl = stripTrailingSlash(publicUrl);
        }

        /**
         * Rewrites the host part of a presigned URL from the internal Docker hostname
         * to the public hostname the browser can resolve.
         */
        public String toPublic(String presignedUrl) {
            if (presignedUrl == null || internalUrl.equals(publicUrl)) {
                return presignedUrl;
            }
            if (presignedUrl.startsWith(internalUrl)) {
                return publicUrl + presignedUrl.substring(internalUrl.length());
            }
            return presignedUrl;
        }

        private static String stripTrailingSlash(String s) {
            if (s == null) return null;
            return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
        }
    }
}
