package com.neko.blog.mq;

import com.neko.blog.config.RabbitMQConfig;
import com.neko.blog.entity.Article;
import com.neko.blog.service.ArticleSearchService;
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
public class ArticleSyncConsumer {

    @Autowired
    private ArticleSearchService articleSearchService;

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ARTICLE_SYNC)
    public void handleSyncMessage(Map<String, Object> message) {
        try {
            // Check if this is a delete message
            if ("delete".equals(message.get("action")) && message.containsKey("articleId")) {
                Long articleId = Long.valueOf(message.get("articleId").toString());
                articleSearchService.deleteArticle(articleId);
                log.info("ES sync: deleted article id={}", articleId);
                return;
            }

            // Otherwise, treat it as an index/update message
            Article article = objectMapper.convertValue(message, Article.class);
            if (article.getStatus() != null && article.getStatus() == 1) {
                articleSearchService.indexArticle(article);
                log.info("ES sync: indexed article id={}", article.getId());
            } else {
                // Non-published status → remove from index
                if (article.getId() != null) {
                    articleSearchService.deleteArticle(article.getId());
                    log.info("ES sync: removed non-published article id={}", article.getId());
                }
            }
        } catch (Exception e) {
            log.error("Failed to process article sync message: {}", message, e);
            throw e; // re-throw to trigger retry (auto-ack mode)
        }
    }
}
