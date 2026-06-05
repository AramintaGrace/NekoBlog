package com.neko.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neko.blog.common.Result;
import com.neko.blog.config.JwtConfig;
import com.neko.blog.dto.SearchResult;
import com.neko.blog.entity.*;
import com.neko.blog.mapper.DocumentTagLinkMapper;
import com.neko.blog.service.DocumentSearchService;
import com.neko.blog.service.DocumentService;
import com.neko.blog.util.JwtUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "文档接口")
@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    
    @Autowired
    private DocumentService documentService;

    @Autowired(required = false)
    private DocumentSearchService documentSearchService;

    @Autowired
    private DocumentTagLinkMapper documentTagLinkMapper;

    @Autowired
    private JwtConfig jwtConfig;
    
    @Operation(summary = "获取文档列表")
    @GetMapping
    public Result<IPage<Document>> getDocuments(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        try {
            Page<Document> page = new Page<>(current, size);
            IPage<Document> result = documentService.getDocuments(page, categoryId, keyword);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取文档列表失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "获取文档详情")
    @GetMapping("/{id}")
    public Result<Document> getDocument(@PathVariable Long id) {
        try {
            Document document = documentService.getDocumentDetail(id);
            if (document == null) {
                return Result.error(404, "文档不存在");
            }
            return Result.success(document);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取文档详情失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "创建文档")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Document> createDocument(@RequestBody Document document, HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(documentService.createDocument(document, userId));
    }

    @Operation(summary = "更新文档")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Document> updateDocument(@PathVariable Long id, @RequestBody Document document, HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(documentService.updateDocument(id, document, userId));
    }
    
    @Operation(summary = "删除文档")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteDocument(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserId(request);
        documentService.deleteDocument(id, userId);
        return Result.success(null);
    }
    
    @Operation(summary = "全文搜索文档")
    @GetMapping("/search")
    public Result<?> searchDocuments(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            if (documentSearchService == null) {
                return Result.error("全文搜索功能未启用");
            }
            org.springframework.data.domain.Page<SearchResult> results = documentSearchService.search(keyword, page, size);
            Map<String, Object> response = new HashMap<>();
            response.put("content", results.getContent());
            response.put("totalElements", results.getTotalElements());
            response.put("totalPages", results.getTotalPages());
            response.put("number", results.getNumber());
            response.put("size", results.getSize());
            return Result.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

    @Operation(summary = "重建文档ES索引（管理员）")
    @PostMapping("/reindex")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> reindex() {
        if (documentSearchService == null) {
            return Result.error("全文搜索功能未启用");
        }
        try {
            long count = documentSearchService.reindexAll();
            Map<String, Object> result = new HashMap<>();
            result.put("indexedCount", count);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("重建索引失败: " + e.getMessage());
        }
    }

    @Operation(summary = "批量删除文档（管理员）")
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> batchDelete(@RequestBody Map<String, List<Long>> body, HttpServletRequest request) {
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) return Result.error("请选择要删除的文档");
        Long userId = getUserId(request);
        int count = 0;
        for (Long id : ids) {
            try { documentService.deleteDocument(id, userId); count++; }
            catch (Exception e) { e.printStackTrace(); }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("deleted", count);
        return Result.success(result);
    }

    private Long getUserId(HttpServletRequest request) {
        String token = JwtUtil.getTokenFromRequest(request);
        if (token != null && !jwtConfig.isTokenExpired(token)) {
            try {
                var claims = jwtConfig.parseToken(token);
                return claims.get("userId", Long.class);
            } catch (Exception e) {
                // Token解析失败
            }
        }
        return null;
    }
}

