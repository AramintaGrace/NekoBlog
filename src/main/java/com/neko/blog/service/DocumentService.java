package com.neko.blog.service;

import com.neko.blog.entity.Document;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface DocumentService extends IService<Document> {
    IPage<Document> getDocuments(Page<Document> page, Long categoryId, String keyword);
    Document getDocumentDetail(Long id);
    Document createDocument(Document document, Long authorId);
    Document updateDocument(Long id, Document document, Long userId);
    void deleteDocument(Long id, Long userId);
}

