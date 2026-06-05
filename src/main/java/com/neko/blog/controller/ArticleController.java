package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.config.JwtConfig;
import com.neko.blog.dto.SearchResult;
import com.neko.blog.entity.Article;
import com.neko.blog.service.ArticleSearchService;
import com.neko.blog.service.ArticleService;
import com.neko.blog.util.JwtUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "文章接口")
@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;

    @Autowired(required = false)
    private ArticleSearchService articleSearchService;

    @Autowired
    private JwtConfig jwtConfig;
    
    @Data
    public static class ArticleRequest {
        private String title;
        private String summary;
        private String content;
        private String coverUrl;
        private String category;
        private Integer status;
        private Integer isTop;
        private List<Long> tagIds;
    }
    
    @Operation(summary = "获取文章列表")
    @GetMapping
    public Result<IPage<Article>> getArticles(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        try {
            Page<Article> page = new Page<>(current, size);
            IPage<Article> result = articleService.getPublishedArticles(page, category, keyword);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取文章列表失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "获取文章详情")
    @GetMapping("/{id}")
    public Result<Article> getArticle(@PathVariable Long id) {
        try {
            Article article = articleService.getArticleDetail(id);
            if (article == null) {
                return Result.error(404, "文章不存在");
            }
            return Result.success(article);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取文章详情失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "获取文章标签")
    @GetMapping("/{id}/tags")
    public Result<List<Long>> getArticleTags(@PathVariable Long id) {
        try {
            List<Long> tagIds = articleService.getArticleTagIds(id);
            return Result.success(tagIds);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取文章标签失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "创建文章")
    @PostMapping
    public Result<Article> createArticle(@RequestBody ArticleRequest request, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setSummary(request.getSummary());
        article.setContent(request.getContent());
        article.setCoverUrl(request.getCoverUrl());
        article.setCategory(request.getCategory());
        article.setStatus(request.getStatus());
        article.setIsTop(request.getIsTop());
        Article created = articleService.createArticle(article, userId, request.getTagIds());
        return Result.success(created);
    }
    
    @Operation(summary = "更新文章")
    @PutMapping("/{id}")
    public Result<Article> updateArticle(@PathVariable Long id, @RequestBody ArticleRequest request, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setSummary(request.getSummary());
        article.setContent(request.getContent());
        article.setCoverUrl(request.getCoverUrl());
        article.setCategory(request.getCategory());
        article.setStatus(request.getStatus());
        article.setIsTop(request.getIsTop());
        Article updated = articleService.updateArticle(id, article, userId, request.getTagIds());
        return Result.success(updated);
    }
    
    @Operation(summary = "删除文章")
    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        articleService.deleteArticle(id, userId);
        return Result.success(null);
    }
    
    @Operation(summary = "获取所有文章（管理后台，包括草稿）")
    @GetMapping("/admin/all")
    public Result<IPage<Article>> getAllArticles(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getUserId(httpRequest);
            if (userId == null) {
                return Result.error("未登录或登录已过期");
            }
            Page<Article> page = new Page<>(current, size);
            IPage<Article> result = articleService.getAllArticles(page, category, keyword, userId);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取文章列表失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "全文搜索文章")
    @GetMapping("/search")
    public Result<?> searchArticles(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            if (articleSearchService == null) {
                return Result.error("全文搜索功能未启用");
            }
            org.springframework.data.domain.Page<SearchResult> results = articleSearchService.search(keyword, page, size);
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

    @Operation(summary = "获取热门文章")
    @GetMapping("/popular")
    public Result<List<Article>> getPopularArticles(
            @RequestParam(defaultValue = "5") Integer limit) {
        try {
            List<Article> articles = articleService.getPopularArticles(limit);
            return Result.success(articles);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取热门文章失败: " + e.getMessage());
        }
    }

    @Operation(summary = "点赞文章")
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> likeArticle(@PathVariable Long id) {
        try {
            int likeCount = articleService.likeArticle(id);
            Map<String, Object> result = new HashMap<>();
            result.put("likeCount", likeCount);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "取消点赞")
    @DeleteMapping("/{id}/like")
    public Result<Map<String, Object>> unlikeArticle(@PathVariable Long id) {
        try {
            int likeCount = articleService.unlikeArticle(id);
            Map<String, Object> result = new HashMap<>();
            result.put("likeCount", likeCount);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "重建ES索引（管理员）")
    @PostMapping("/admin/reindex")
    public Result<Map<String, Object>> reindex(HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        if (articleSearchService == null) {
            return Result.error("全文搜索功能未启用");
        }
        try {
            long count = articleSearchService.reindexAll();
            Map<String, Object> result = new HashMap<>();
            result.put("indexedCount", count);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("重建索引失败: " + e.getMessage());
        }
    }

    @Operation(summary = "批量删除文章（管理员）")
    @DeleteMapping("/admin/batch")
    public Result<Map<String, Object>> batchDelete(@RequestBody Map<String, List<Long>> body, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        if (userId == null) return Result.error("未登录或登录已过期");
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) return Result.error("请选择要删除的文章");
        int count = 0;
        for (Long id : ids) {
            try { articleService.removeById(id); count++; }
            catch (Exception e) { e.printStackTrace(); }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("deleted", count);
        return Result.success(result);
    }

    @Operation(summary = "批量更新文章状态（管理员）")
    @PutMapping("/admin/batch/status")
    public Result<Map<String, Object>> batchUpdateStatus(@RequestBody Map<String, Object> body, HttpServletRequest httpRequest) {
        Long userId = getUserId(httpRequest);
        if (userId == null) return Result.error("未登录或登录已过期");
        List<Integer> idList = (List<Integer>) body.get("ids");
        Integer status = (Integer) body.get("status");
        if (idList == null || idList.isEmpty() || status == null) return Result.error("参数错误");
        int count = 0;
        for (Integer id : idList) {
            try {
                Article a = new Article();
                a.setId(Long.valueOf(id));
                a.setStatus(status);
                articleService.updateArticle(Long.valueOf(id), a, userId, null);
                count++;
            } catch (Exception e) { e.printStackTrace(); }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("updated", count);
        return Result.success(result);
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
}
