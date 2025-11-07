package com.mwu.common.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class MinioBucketInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MinioBucketInitializer.class);

    private final MinioClient minioClient;
    private final String bucketName;

    public MinioBucketInitializer(MinioClient minioClient,
                                  @Value("${minio.bucket:flashsale}") String bucketName) {
        this.minioClient = minioClient;
        this.bucketName = bucketName;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            System.out.println("Initializing MinIO bucket: " + bucketName);
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build());
            if (exists) {
                log.info("MinIO bucket '{}' already exists", bucketName);
            } else {
                log.info("Creating MinIO bucket '{}'", bucketName);
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Bucket '{}' created", bucketName);
            }
            System.out.println("Bucket initialization completed");
        } catch (Exception e) {
            log.error("Failed to ensure MinIO bucket '{}': {}", bucketName, e.getMessage(), e);
        }
    }
}