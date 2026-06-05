package com.neko.blog.repository;

import com.neko.blog.document.ArticleDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticleSearchRepository
        extends ElasticsearchRepository<ArticleDocument, Long> {
}
