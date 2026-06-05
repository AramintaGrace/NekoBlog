package com.neko.blog.util;

import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * 文件上传验证工具类
 */
public class FileUploadValidator {
    
    // 允许的图片类型
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
        "image/jpeg", "image/jpg", "image/png", "image/gif", 
        "image/webp", "image/bmp", "image/svg+xml"
    );
    
    // 允许的文件扩展名
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
        ".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".svg",
        ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".txt", ".md"
    );
    
    // 最大文件大小（10MB）
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    
    /**
     * 验证文件类型
     */
    public static boolean isValidImageType(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase());
    }
    
    /**
     * 验证文件扩展名
     */
    public static boolean isValidExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return false;
        }
        String lowerFilename = filename.toLowerCase();
        return ALLOWED_EXTENSIONS.stream()
            .anyMatch(lowerFilename::endsWith);
    }
    
    /**
     * 验证文件大小
     */
    public static boolean isValidSize(MultipartFile file) {
        return file.getSize() > 0 && file.getSize() <= MAX_FILE_SIZE;
    }
    
    /**
     * 清理文件名，防止路径遍历攻击
     */
    public static String sanitizeFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "file";
        }
        // 移除路径分隔符和特殊字符
        String sanitized = filename
            .replaceAll("[/\\\\]", "")  // 移除路径分隔符
            .replaceAll("[^a-zA-Z0-9._-]", "_")  // 只保留字母、数字、点、下划线、连字符
            .replaceAll("\\.\\.", "");  // 移除路径遍历
        
        // 确保文件名不为空
        if (sanitized.isEmpty() || sanitized.equals(".") || sanitized.equals("..")) {
            return "file";
        }
        
        return sanitized;
    }
    
    /**
     * 综合验证文件
     */
    public static ValidationResult validateFile(MultipartFile file, boolean imageOnly) {
        if (file == null || file.isEmpty()) {
            return new ValidationResult(false, "文件不能为空");
        }
        
        if (!isValidSize(file)) {
            return new ValidationResult(false, "文件大小不能超过 10MB");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            return new ValidationResult(false, "文件名不能为空");
        }
        
        if (!isValidExtension(originalFilename)) {
            return new ValidationResult(false, "不支持的文件类型");
        }
        
        if (imageOnly && !isValidImageType(file)) {
            return new ValidationResult(false, "只支持图片文件");
        }
        
        return new ValidationResult(true, "验证通过");
    }
    
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        
        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getMessage() {
            return message;
        }
    }
}

