package com.neko.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neko.blog.entity.FileObject;
import org.springframework.web.multipart.MultipartFile;

public interface OssService extends IService<FileObject> {
    FileObject uploadFile(MultipartFile file, Long userId, String folder);
    void deleteFile(String ossKey);
    String uploadMarkdown(String content, String fileName, Long userId);
    String getPresignedUrl(String ossKey, Integer expirySeconds);
}
