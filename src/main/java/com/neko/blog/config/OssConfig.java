package com.neko.blog.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OssConfig {

    @Value("${minio.endpoint:}")
    private String endpoint;

    @Value("${minio.access-key:}")
    private String accessKey;

    @Value("${minio.secret-key:}")
    private String secretKey;

    @Bean
    @ConditionalOnProperty(name = "file.storage.type", havingValue = "minio")
    public MinioClient minioClient() {
        if (endpoint == null || endpoint.isEmpty() ||
            accessKey == null || accessKey.isEmpty() ||
            secretKey == null || secretKey.isEmpty()) {
            return null;
        }
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
