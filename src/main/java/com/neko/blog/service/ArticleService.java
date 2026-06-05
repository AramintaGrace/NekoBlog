package com.neko.blog.service;

import com.neko.blog.entity.Article;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ArticleService extends IService<Article> {
    IPage<Article> getPublishedArticles(Page<Article> page, String category, String keyword);
    IPage<Article> getAllArticles(Page<Article> page, String category, String keyword, Long authorId);
    Article getArticleDetail(Long id);
    Article createArticle(Article article, Long authorId, List<Long> tagIds);
    Article updateArticle(Long id, Article article, Long userId, List<Long> tagIds);
    void deleteArticle(Long id, Long userId);
    List<Long> getArticleTagIds(Long articleId);
    List<Article> getPopularArticles(int limit);
    int likeArticle(Long id);
    int unlikeArticle(Long id);
}

