package com.neko.blog.service;

import com.neko.blog.dto.SearchResult;
import org.springframework.data.domain.Page;

public interface DocumentSearchService {

    Page<SearchResult> search(String keyword, int page, int size);

    void indexDocument(com.neko.blog.entity.Document document);

    void deleteDocument(Long documentId);

    long reindexAll();
}
