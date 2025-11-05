package com.mwu.common.repository;

import com.mwu.common.mode.mongo.FileNameMapping;
import io.minio.MinioClient;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.logging.Logger;
public interface FileNameMappingRepository extends MongoRepository<FileNameMapping, String> {
    Optional<FileNameMapping> findByOriginalFileName(String originalFileName);

    Optional<FileNameMapping> findByUniqueFileName(String uniqueFileName);

    Optional<FileNameMapping> findFirstByFileMd5(String fileMd5);
}

