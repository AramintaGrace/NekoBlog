package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.config.JwtConfig;
import com.neko.blog.entity.FileObject;
import com.neko.blog.service.OssService;
import com.neko.blog.util.FileUploadValidator;
import com.neko.blog.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "文件上传接口")
@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private OssService ossService;

    @Autowired
    private JwtConfig jwtConfig;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result<FileObject> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false, defaultValue = "images") String folder,
            HttpServletRequest request) {
        try {
            // 验证文件
            FileUploadValidator.ValidationResult validation =
                FileUploadValidator.validateFile(file, folder.equals("covers") || folder.equals("images"));
            if (!validation.isValid()) {
                return Result.error(validation.getMessage());
            }

            // 从请求中获取用户ID
            Long userId = getUserId(request);
            if (userId == null) {
                return Result.error("未登录或登录已过期");
            }

            FileObject fileObject = ossService.uploadFile(file, userId, folder);
            return Result.success(fileObject);
        } catch (Exception e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "上传Markdown文件")
    @PostMapping("/upload-markdown")
    public Result<String> uploadMarkdown(
            @RequestBody MarkdownRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getUserId(httpRequest);
            if (userId == null) {
                return Result.error("未登录或登录已过期");
            }

            // 验证文件名
            if (request.getFileName() == null || request.getFileName().trim().isEmpty()) {
                return Result.error("文件名不能为空");
            }

            String sanitizedFileName = FileUploadValidator.sanitizeFilename(request.getFileName());
            String url = ossService.uploadMarkdown(request.getContent(), sanitizedFileName, userId);
            return Result.success(url);
        } catch (Exception e) {
            return Result.error("Markdown上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取文件列表")
    @GetMapping
    public Result<Page<FileObject>> listFiles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String folder,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            if (userId == null) {
                return Result.error("未登录或登录已过期");
            }

            QueryWrapper<FileObject> query = new QueryWrapper<>();
            query.eq("user_id", userId);
            if (folder != null && !folder.isEmpty()) {
                query.likeRight("oss_key", folder + "/");
            }
            query.orderByDesc("created_at");

            Page<FileObject> result = ossService.page(new Page<>(page, size), query);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取文件列表失败: " + e.getMessage());
        }
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    public Result<?> deleteFile(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            if (userId == null) {
                return Result.error("未登录或登录已过期");
            }

            FileObject file = ossService.getById(id);
            if (file == null) {
                return Result.error("文件不存在");
            }
            if (!file.getUserId().equals(userId)) {
                return Result.error("无权删除此文件");
            }

            ossService.deleteFile(file.getOssKey());
            ossService.removeById(id);
            return Result.success("文件已删除");
        } catch (Exception e) {
            return Result.error("文件删除失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取文件预签名URL")
    @GetMapping("/{id}/url")
    public Result<Map<String, String>> getFileUrl(
            @PathVariable Long id,
            @RequestParam(required = false) Integer expiry,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            if (userId == null) {
                return Result.error("未登录或登录已过期");
            }

            FileObject file = ossService.getById(id);
            if (file == null) {
                return Result.error("文件不存在");
            }

            String presignedUrl = ossService.getPresignedUrl(file.getOssKey(), expiry);
            return Result.success(Map.of("url", presignedUrl, "fileName", file.getFileName()));
        } catch (Exception e) {
            return Result.error("获取文件URL失败: " + e.getMessage());
        }
    }

    private Long getUserId(HttpServletRequest request) {
        try {
            String token = JwtUtil.getTokenFromRequest(request);
            if (token != null && !jwtConfig.isTokenExpired(token)) {
                Claims claims = jwtConfig.parseToken(token);
                return claims.get("userId", Long.class);
            }
        } catch (Exception e) {
            // Token解析失败
        }
        return null;
    }

    @Data
    static class MarkdownRequest {
        private String content;
        private String fileName;
    }
}
