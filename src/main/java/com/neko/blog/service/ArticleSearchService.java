package com.neko.blog.service;

import com.neko.blog.dto.SearchResult;
import org.springframework.data.domain.Page;

public interface ArticleSearchService {

    /**
     * Search published articles by keyword.
     * Uses BM25 with field boosting: title^3 > summary^2 > content^1.
     * Supports pinyin fuzzy matching and IK Chinese word segmentation.
     *
     * @param keyword search query
     * @param page    zero-based page number
     * @param size    page size
     * @return paginated search results with highlights
     */
    Page<SearchResult> search(String keyword, int page, int size);

    /**
     * Index or update an article document in ES.
     * Called by the sync consumer.
     */
    void indexArticle(com.neko.blog.entity.Article article);

    /**
     * Remove an article from the ES index (soft-delete in DB -> delete from ES).
     */
    void deleteArticle(Long articleId);

    /**
     * Reindex all published articles from MySQL into ES.
     * Used for initial data load or recovery.
     */
    long reindexAll();
}
