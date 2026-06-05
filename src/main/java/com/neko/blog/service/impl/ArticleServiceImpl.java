package com.neko.blog.service.impl;

import com.neko.blog.config.RabbitMQConfig;
import com.neko.blog.entity.Article;
import com.neko.blog.mapper.ArticleMapper;
import com.neko.blog.service.ArticleService;
import com.neko.blog.service.ArticleTagService;
import com.neko.blog.service.MarkdownService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private MarkdownService markdownService;

    @Autowired
    private ArticleTagService articleTagService;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Override
    public IPage<Article> getPublishedArticles(Page<Article> page, String category, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Article::getCategory, category);
        } else {
            // 如果没有指定分类，排除项目文章（PROJECT）
            wrapper.ne(Article::getCategory, "PROJECT");
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword));
        }
        wrapper.orderByDesc(Article::getIsTop);
        wrapper.orderByDesc(Article::getPublishedAt);
        return page(page, wrapper);
    }
    
    @Override
    public IPage<Article> getAllArticles(Page<Article> page, String category, String keyword, Long authorId) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        // 不限制status，显示所有状态的文章（包括草稿）
        wrapper.ne(Article::getStatus, 2); // 排除已删除的文章（status=2）
        if (authorId != null) {
            wrapper.eq(Article::getAuthorId, authorId);
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Article::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or().like(Article::getSummary, keyword));
        }
        wrapper.orderByDesc(Article::getIsTop);
        wrapper.orderByDesc(Article::getUpdatedAt);
        wrapper.orderByDesc(Article::getPublishedAt);
        return page(page, wrapper);
    }
    
    @Override
    public Article getArticleDetail(Long id) {
        Article article = getById(id);
        if (article != null && article.getStatus() == 1) {
            article.setViewCount(article.getViewCount() + 1);
            updateById(article);
        }
        return article;
    }
    
    @Override
    @Transactional
    public Article createArticle(Article article, Long authorId, List<Long> tagIds) {
        article.setAuthorId(authorId);
        // 如果前端没有传status，默认为草稿(0)
        if (article.getStatus() == null) {
            article.setStatus(0);
        }
        // 初始化计数
        if (article.getViewCount() == null) {
            article.setViewCount(0);
        }
        if (article.getLikeCount() == null) {
            article.setLikeCount(0);
        }
        // 将Markdown内容转换为HTML
        if (article.getContent() != null && !article.getContent().isEmpty()) {
            article.setHtmlContent(markdownService.markdownToHtml(article.getContent()));
            // 自动生成摘要：取内容前150个字符
            if (article.getSummary() == null || article.getSummary().isEmpty()) {
                String content = article.getContent().replaceAll("#{1,6}\\s*", "").replaceAll("[*_~>`\\[\\]()]", "").trim();
                int len = Math.min(content.length(), 150);
                article.setSummary(content.substring(0, len) + (content.length() > 150 ? "..." : ""));
            }
        }
        // 如果状态为已发布(1)，设置发布时间
        if (article.getStatus() == 1 && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        save(article);
        
        // 设置标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            articleTagService.setArticleTags(article.getId(), tagIds);
        }

        // 如果文章已发布，异步同步到 Elasticsearch
        if (article.getStatus() == 1) {
            sendArticleSyncMessage(article);
        }

        return article;
    }

    @Override
    @Transactional
    public Article updateArticle(Long id, Article article, Long userId, List<Long> tagIds) {
        Article existing = getById(id);
        if (existing == null || !existing.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权修改此文章");
        }
        article.setId(id);
        // 将Markdown内容转换为HTML（如果内容有变化）
        if (article.getContent() != null && !article.getContent().isEmpty()) {
            article.setHtmlContent(markdownService.markdownToHtml(article.getContent()));
            // 自动生成摘要：取内容前150个字符
            if (article.getSummary() == null || article.getSummary().isEmpty()) {
                String content = article.getContent().replaceAll("#{1,6}\\s*", "").replaceAll("[*_~>`\\[\\]()]", "").trim();
                int len = Math.min(content.length(), 150);
                article.setSummary(content.substring(0, len) + (content.length() > 150 ? "..." : ""));
            }
        }
        // 如果从草稿变为已发布，设置发布时间
        if (article.getStatus() != null && article.getStatus() == 1 && existing.getStatus() != 1) {
            article.setPublishedAt(LocalDateTime.now());
        }
        // 如果更新为已发布状态但发布时间为空，设置发布时间
        if (article.getStatus() != null && article.getStatus() == 1 && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        updateById(article);

        // 更新标签关联
        if (tagIds != null) {
            articleTagService.setArticleTags(id, tagIds);
        }

        // 异步同步到 Elasticsearch
        if (article.getStatus() != null) {
            if (article.getStatus() == 1) {
                // Published → index in ES
                Article fullArticle = getById(id);
                sendArticleSyncMessage(fullArticle);
            } else if (article.getStatus() == 2) {
                // Deleted → remove from ES
                sendArticleDeleteMessage(id);
            }
        }

        return article;
    }

    @Override
    @Transactional
    public void deleteArticle(Long id, Long userId) {
        Article article = getById(id);
        if (article == null || !article.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权删除此文章");
        }
        removeById(id);

        // 删除标签关联
        articleTagService.deleteByArticleId(id);

        // 异步从 ES 删除
        sendArticleDeleteMessage(id);
    }

    /**
     * Send article sync message to RabbitMQ (non-blocking, best-effort)
     */
    private void sendArticleSyncMessage(Article article) {
        try {
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_ARTICLE,
                RabbitMQConfig.RK_ARTICLE_SYNC,
                article
            );
            log.info("Sent article sync message: id={}", article.getId());
        } catch (Exception e) {
            log.error("Failed to send article sync message: id={}", article.getId(), e);
        }
    }

    /**
     * Send article delete message to RabbitMQ (non-blocking, best-effort)
     */
    private void sendArticleDeleteMessage(Long articleId) {
        try {
            Map<String, Object> deleteMsg = new HashMap<>();
            deleteMsg.put("action", "delete");
            deleteMsg.put("articleId", articleId);
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_ARTICLE,
                RabbitMQConfig.RK_ARTICLE_SYNC,
                deleteMsg
            );
            log.info("Sent article delete message: id={}", articleId);
        } catch (Exception e) {
            log.error("Failed to send article delete message: id={}", articleId, e);
        }
    }

    @Override
    public List<Article> getPopularArticles(int limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1)
               .orderByDesc(Article::getViewCount)
               .last("LIMIT " + limit);
        return list(wrapper);
    }

    @Override
    public int likeArticle(Long id) {
        Article article = getById(id);
        if (article == null || article.getStatus() != 1) {
            throw new RuntimeException("文章不存在或未发布");
        }
        article.setLikeCount((article.getLikeCount() == null ? 0 : article.getLikeCount()) + 1);
        updateById(article);
        return article.getLikeCount();
    }

    @Override
    public int unlikeArticle(Long id) {
        Article article = getById(id);
        if (article == null || article.getStatus() != 1) {
            throw new RuntimeException("文章不存在或未发布");
        }
        int count = Math.max(0, (article.getLikeCount() == null ? 0 : article.getLikeCount()) - 1);
        article.setLikeCount(count);
        updateById(article);
        return count;
    }

    @Override
    public List<Long> getArticleTagIds(Long articleId) {
        return articleTagService.getTagIdsByArticleId(articleId);
    }
}

