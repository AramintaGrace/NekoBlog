package com.neko.blog.repository;

import com.neko.blog.document.DocumentDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentSearchRepository
        extends ElasticsearchRepository<DocumentDocument, Long> {
}
