package com.neko.blog.service.impl;

import com.neko.blog.entity.FileObject;
import com.neko.blog.mapper.FileObjectMapper;
import com.neko.blog.service.OssService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OssServiceImpl extends ServiceImpl<FileObjectMapper, FileObject> implements OssService {

    private static final Logger log = LoggerFactory.getLogger(OssServiceImpl.class);

    @Autowired(required = false)
    private MinioClient minioClient;

    @Value("${minio.bucket-name:}")
    private String bucketName;

    @Value("${file.storage.type:local}")
    private String storageType;

    @Value("${file.storage.local.path:uploads}")
    private String localStoragePath;

    @Value("${file.storage.local.url-prefix:/uploads/}")
    private String localUrlPrefix;

    @Value("${file.storage.minio.url-prefix:}")
    private String minioUrlPrefix;

    /**
     * 初始化时自动创建 MinIO Bucket（如果不存在）并设置公开读策略
     */
    @PostConstruct
    public void init() {
        if ("minio".equals(storageType) && minioClient != null
                && bucketName != null && !bucketName.isEmpty()) {
            try {
                boolean exists = minioClient.bucketExists(
                        BucketExistsArgs.builder().bucket(bucketName).build());
                if (!exists) {
                    minioClient.makeBucket(
                            MakeBucketArgs.builder().bucket(bucketName).build());
                    log.info("MinIO Bucket [{}] 创建成功", bucketName);
                } else {
                    log.info("MinIO Bucket [{}] 已存在", bucketName);
                }
                // 设置 bucket 为公开读（允许直接通过 URL 访问文件）
                String policy = "{\"Version\":\"2012-10-17\",\"Statement\":[{\"Effect\":\"Allow\",\"Principal\":{\"AWS\":\"*\"},\"Action\":[\"s3:GetObject\"],\"Resource\":[\"arn:aws:s3:::" + bucketName + "/*\"]}]}";
                minioClient.setBucketPolicy(
                        SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build());
                log.info("MinIO Bucket [{}] 公开读策略设置成功", bucketName);
            } catch (Exception e) {
                log.warn("MinIO Bucket [{}] 初始化失败: {}", bucketName, e.getMessage());
            }
        }
    }

    @Override
    public FileObject uploadFile(MultipartFile file, Long userId, String folder) {
        try {
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                throw new RuntimeException("文件名不能为空");
            }

            // 清理文件名，防止路径遍历攻击
            String sanitizedFilename = com.neko.blog.util.FileUploadValidator.sanitizeFilename(originalFilename);

            // 获取文件扩展名
            int lastDotIndex = sanitizedFilename.lastIndexOf(".");
            String extension = lastDotIndex > 0 ? sanitizedFilename.substring(lastDotIndex) : "";
            String fileName = UUID.randomUUID().toString() + extension;
            String fileKey = folder + "/" + fileName;

            String fileUrl;

            // 根据配置选择存储方式
            if ("minio".equals(storageType) && minioClient != null
                    && bucketName != null && !bucketName.isEmpty()) {
                // 使用 MinIO 存储
                try (InputStream inputStream = file.getInputStream()) {
                    minioClient.putObject(
                            PutObjectArgs.builder()
                                    .bucket(bucketName)
                                    .object(fileKey)
                                    .stream(inputStream, file.getSize(), -1)
                                    .contentType(file.getContentType())
                                    .build());
                }
                fileUrl = minioUrlPrefix + fileKey;
            } else {
                // 使用本地存储
                Path uploadDir = Paths.get(localStoragePath, folder);
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }

                Path filePath = uploadDir.resolve(fileName);
                Files.copy(file.getInputStream(), filePath);
                fileUrl = localUrlPrefix + fileKey;
            }

            FileObject fileObject = new FileObject();
            fileObject.setUserId(userId);
            fileObject.setOssBucket(bucketName != null && !bucketName.isEmpty() ? bucketName : "local");
            fileObject.setOssKey(fileKey);
            fileObject.setUrl(fileUrl);
            fileObject.setFileName(originalFilename);
            fileObject.setFileType(file.getContentType());
            fileObject.setFileSize(file.getSize());
            fileObject.setCreatedAt(LocalDateTime.now());
            save(fileObject);

            return fileObject;
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String ossKey) {
        try {
            if ("minio".equals(storageType) && minioClient != null
                    && bucketName != null && !bucketName.isEmpty()) {
                // 使用 MinIO 删除
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucketName)
                                .object(ossKey)
                                .build());
            } else {
                // 使用本地存储删除
                Path filePath = Paths.get(localStoragePath, ossKey);
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("文件删除失败: " + e.getMessage());
        }
    }

    @Override
    public String uploadMarkdown(String content, String fileName, Long userId) {
        try {
            String fileKey = "markdown/" + UUID.randomUUID().toString() + ".md";
            String fileUrl;
            byte[] contentBytes = content.getBytes("UTF-8");

            // 根据配置选择存储方式
            if ("minio".equals(storageType) && minioClient != null
                    && bucketName != null && !bucketName.isEmpty()) {
                // 使用 MinIO 存储
                try (InputStream inputStream = new ByteArrayInputStream(contentBytes)) {
                    minioClient.putObject(
                            PutObjectArgs.builder()
                                    .bucket(bucketName)
                                    .object(fileKey)
                                    .stream(inputStream, contentBytes.length, -1)
                                    .contentType("text/markdown")
                                    .build());
                }
                fileUrl = minioUrlPrefix + fileKey;
            } else {
                // 使用本地存储
                Path uploadDir = Paths.get(localStoragePath, "markdown");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }

                Path filePath = uploadDir.resolve(fileKey.substring("markdown/".length()));
                Files.write(filePath, contentBytes);
                fileUrl = localUrlPrefix + fileKey;
            }

            FileObject fileObject = new FileObject();
            fileObject.setUserId(userId);
            fileObject.setOssBucket(bucketName != null && !bucketName.isEmpty() ? bucketName : "local");
            fileObject.setOssKey(fileKey);
            fileObject.setUrl(fileUrl);
            fileObject.setFileName(fileName);
            fileObject.setFileType("text/markdown");
            fileObject.setFileSize((long) contentBytes.length);
            fileObject.setCreatedAt(LocalDateTime.now());
            save(fileObject);

            return fileUrl;
        } catch (Exception e) {
            throw new RuntimeException("Markdown上传失败: " + e.getMessage());
        }
    }

    @Override
    public String getPresignedUrl(String ossKey, Integer expirySeconds) {
        try {
            if ("minio".equals(storageType) && minioClient != null
                    && bucketName != null && !bucketName.isEmpty()) {
                int expiry = (expirySeconds != null && expirySeconds > 0) ? expirySeconds : 3600;
                return minioClient.getPresignedObjectUrl(
                        GetPresignedObjectUrlArgs.builder()
                                .bucket(bucketName)
                                .object(ossKey)
                                .method(Method.GET)
                                .expiry(expiry)
                                .build());
            }
            // 本地存储直接返回 URL
            return localUrlPrefix + ossKey;
        } catch (Exception e) {
            throw new RuntimeException("获取预签名URL失败: " + e.getMessage());
        }
    }
}
