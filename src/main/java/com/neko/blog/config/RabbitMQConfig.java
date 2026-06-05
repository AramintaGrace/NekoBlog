package com.neko.blog.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ==================== Exchange Names ====================
    public static final String EXCHANGE_ARTICLE = "blog.article.exchange";
    public static final String EXCHANGE_ACCESS_LOG = "blog.access-log.exchange";

    // ==================== Queue Names ====================
    public static final String QUEUE_ARTICLE_SYNC = "blog.article.sync.queue";
    public static final String QUEUE_PROJECT_SYNC = "blog.project.sync.queue";
    public static final String QUEUE_DOCUMENT_SYNC = "blog.document.sync.queue";
    public static final String QUEUE_ACCESS_LOG = "blog.access-log.queue";

    // ==================== Routing Keys ====================
    public static final String RK_ARTICLE_SYNC = "article.sync";
    public static final String RK_PROJECT_SYNC = "project.sync";
    public static final String RK_DOCUMENT_SYNC = "document.sync";
    public static final String RK_ACCESS_LOG = "access.log";

    // ==================== Exchanges ====================
    @Bean
    public TopicExchange articleExchange() {
        return new TopicExchange(EXCHANGE_ARTICLE);
    }

    @Bean
    public DirectExchange accessLogExchange() {
        return new DirectExchange(EXCHANGE_ACCESS_LOG);
    }

    // ==================== Queues ====================
    @Bean
    public Queue articleSyncQueue() {
        return QueueBuilder.durable(QUEUE_ARTICLE_SYNC).build();
    }

    @Bean
    public Queue projectSyncQueue() {
        return QueueBuilder.durable(QUEUE_PROJECT_SYNC).build();
    }

    @Bean
    public Queue documentSyncQueue() {
        return QueueBuilder.durable(QUEUE_DOCUMENT_SYNC).build();
    }

    @Bean
    public Queue accessLogQueue() {
        return QueueBuilder.durable(QUEUE_ACCESS_LOG)
                .ttl(7 * 24 * 60 * 60 * 1000)
                .build();
    }

    // ==================== Bindings ====================
    @Bean
    public Binding articleSyncBinding() {
        return BindingBuilder.bind(articleSyncQueue())
                .to(articleExchange())
                .with(RK_ARTICLE_SYNC);
    }

    @Bean
    public Binding projectSyncBinding() {
        return BindingBuilder.bind(projectSyncQueue())
                .to(articleExchange())
                .with(RK_PROJECT_SYNC);
    }

    @Bean
    public Binding documentSyncBinding() {
        return BindingBuilder.bind(documentSyncQueue())
                .to(articleExchange())
                .with(RK_DOCUMENT_SYNC);
    }

    @Bean
    public Binding accessLogBinding() {
        return BindingBuilder.bind(accessLogQueue())
                .to(accessLogExchange())
                .with(RK_ACCESS_LOG);
    }

    // ==================== RabbitTemplate ====================
    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                          MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                System.err.println("RabbitMQ message failed to reach exchange: " + cause);
            }
        });
        return template;
    }
}
