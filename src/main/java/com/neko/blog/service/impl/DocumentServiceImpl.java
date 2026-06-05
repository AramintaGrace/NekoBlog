package com.neko.blog.service.impl;

import com.neko.blog.config.RabbitMQConfig;
import com.neko.blog.entity.Document;
import com.neko.blog.mapper.DocumentMapper;
import com.neko.blog.service.DocumentService;
import com.neko.blog.service.DocCategoryService;
import com.neko.blog.service.MarkdownService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {

    @Autowired
    private MarkdownService markdownService;

    @Autowired
    @Lazy
    private DocCategoryService docCategoryService;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Override
    public IPage<Document> getDocuments(Page<Document> page, Long categoryId, String keyword) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Document::getStatus, 2); // 排除已删除的
        if (categoryId != null) {
            wrapper.eq(Document::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Document::getTitle, keyword)
                    );
        }
        wrapper.orderByDesc(Document::getSortOrder);
        wrapper.orderByDesc(Document::getPublishedAt);
        wrapper.orderByDesc(Document::getCreatedAt);
        return page(page, wrapper);
    }
    
    @Override
    public Document getDocumentDetail(Long id) {
        Document document = getById(id);
        if (document != null) {
            // 如果content不为空，始终重新生成htmlContent以确保使用最新的渲染逻辑
            // 这样可以修复之前表格未正确渲染的问题
            if (document.getContent() != null && !document.getContent().trim().isEmpty()) {
                try {
                    String html = markdownService.markdownToHtml(document.getContent());
                    document.setHtmlContent(html);
                    // 更新数据库中的htmlContent
                    updateById(document);
                } catch (Exception e) {
                    System.err.println("Markdown转换失败: " + e.getMessage());
                    e.printStackTrace();
                    // 转换失败时，如果htmlContent为空，至少返回原始内容
                    if (document.getHtmlContent() == null || document.getHtmlContent().trim().isEmpty()) {
                        document.setHtmlContent("<pre>" + document.getContent() + "</pre>");
                    }
                }
            }
            
            // 更新浏览量（仅已发布的文档）
            if (document.getStatus() == 1) {
                document.setViewCount(document.getViewCount() + 1);
                updateById(document);
            }
        }
        return document;
    }
    
    @Override
    public Document createDocument(Document document, Long authorId) {
        document.setAuthorId(authorId);
        if (document.getStatus() == null) {
            document.setStatus(0); // 默认为草稿
        }
        if (document.getViewCount() == null) {
            document.setViewCount(0);
        }
        if (document.getSortOrder() == null) {
            document.setSortOrder(0);
        }
        
        // 将Markdown内容转换为HTML
        if (document.getContent() != null && !document.getContent().isEmpty()) {
            document.setHtmlContent(markdownService.markdownToHtml(document.getContent()));
        }
        
        // 如果状态为已发布，设置发布时间
        if (document.getStatus() == 1 && document.getPublishedAt() == null) {
            document.setPublishedAt(LocalDateTime.now());
        }
        
        save(document);

        // 更新分类的文档数量
        docCategoryService.updateDocCount(document.getCategoryId());

        // 如果文档已发布，异步同步到 Elasticsearch
        if (document.getStatus() == 1) {
            sendDocumentSyncMessage(document);
        }

        return document;
    }

    @Override
    public Document updateDocument(Long id, Document document, Long userId) {
        Document existing = getById(id);
        if (existing == null || !existing.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权修改此文档");
        }

        document.setId(id);

        // 将Markdown内容转换为HTML（如果内容有变化）
        if (document.getContent() != null && !document.getContent().isEmpty()) {
            document.setHtmlContent(markdownService.markdownToHtml(document.getContent()));
        }

        // 如果从草稿变为已发布，设置发布时间
        if (document.getStatus() != null && document.getStatus() == 1 && existing.getStatus() != 1) {
            document.setPublishedAt(LocalDateTime.now());
        }

        updateById(document);

        // 如果分类改变了，更新两个分类的文档数量
        if (!existing.getCategoryId().equals(document.getCategoryId())) {
            docCategoryService.updateDocCount(existing.getCategoryId());
            docCategoryService.updateDocCount(document.getCategoryId());
        }

        // 异步同步到 Elasticsearch
        if (document.getStatus() != null) {
            if (document.getStatus() == 1) {
                Document fullDocument = getById(id);
                sendDocumentSyncMessage(fullDocument);
            } else if (document.getStatus() == 2) {
                sendDocumentDeleteMessage(id);
            }
        }

        return document;
    }

    @Override
    public void deleteDocument(Long id, Long userId) {
        Document document = getById(id);
        if (document == null || !document.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权删除此文档");
        }

        removeById(id);

        // 更新分类的文档数量
        docCategoryService.updateDocCount(document.getCategoryId());

        // 异步从 ES 删除
        sendDocumentDeleteMessage(id);
    }

    private void sendDocumentSyncMessage(Document document) {
        try {
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_ARTICLE,
                RabbitMQConfig.RK_DOCUMENT_SYNC,
                document
            );
            log.info("Sent document sync message: id={}", document.getId());
        } catch (Exception e) {
            log.error("Failed to send document sync message: id={}", document.getId(), e);
        }
    }

    private void sendDocumentDeleteMessage(Long documentId) {
        try {
            Map<String, Object> deleteMsg = new HashMap<>();
            deleteMsg.put("action", "delete");
            deleteMsg.put("documentId", documentId);
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_ARTICLE,
                RabbitMQConfig.RK_DOCUMENT_SYNC,
                deleteMsg
            );
            log.info("Sent document delete message: id={}", documentId);
        } catch (Exception e) {
            log.error("Failed to send document delete message: id={}", documentId, e);
        }
    }
}

