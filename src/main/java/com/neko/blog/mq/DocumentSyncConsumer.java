package com.neko.blog.mq;

import com.neko.blog.config.RabbitMQConfig;
import com.neko.blog.entity.Document;
import com.neko.blog.service.DocumentSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@ConditionalOnProperty(name = "blog.elasticsearch.enabled", havingValue = "true", matchIfMissing = false)
public class DocumentSyncConsumer {

    @Autowired
    private DocumentSearchService documentSearchService;

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_DOCUMENT_SYNC)
    public void handleSyncMessage(Map<String, Object> message) {
        try {
            if ("delete".equals(message.get("action")) && message.containsKey("documentId")) {
                Long documentId = Long.valueOf(message.get("documentId").toString());
                documentSearchService.deleteDocument(documentId);
                log.info("ES sync: deleted document id={}", documentId);
                return;
            }

            Document document = objectMapper.convertValue(message, Document.class);
            if (document.getStatus() != null && document.getStatus() == 1) {
                documentSearchService.indexDocument(document);
                log.info("ES sync: indexed document id={}", document.getId());
            } else {
                if (document.getId() != null) {
                    documentSearchService.deleteDocument(document.getId());
                    log.info("ES sync: removed non-published document id={}", document.getId());
                }
            }
        } catch (Exception e) {
            log.error("Failed to process document sync message: {}", message, e);
            throw e;
        }
    }
}
