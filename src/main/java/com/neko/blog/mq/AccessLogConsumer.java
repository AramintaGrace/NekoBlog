package com.neko.blog.mq;

import com.neko.blog.config.RabbitMQConfig;
import com.neko.blog.entity.AccessLog;
import com.neko.blog.mapper.AccessLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Component
public class AccessLogConsumer {

    @Autowired(required = false)
    private AccessLogMapper accessLogMapper;

    /**
     * Consume access log messages and persist to database asynchronously.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_ACCESS_LOG)
    public void handleAccessLog(Map<String, Object> logMessage) {
        try {
            if (accessLogMapper != null) {
                AccessLog accessLog = new AccessLog();
                accessLog.setIp((String) logMessage.get("ip"));
                accessLog.setUri((String) logMessage.get("uri"));
                accessLog.setMethod((String) logMessage.get("method"));
                accessLog.setUserAgent((String) logMessage.get("userAgent"));
                accessLog.setReferer((String) logMessage.get("referer"));

                Object responseTimeObj = logMessage.get("responseTime");
                if (responseTimeObj instanceof Integer) {
                    accessLog.setResponseTime((Integer) responseTimeObj);
                } else if (responseTimeObj instanceof Number) {
                    accessLog.setResponseTime(((Number) responseTimeObj).intValue());
                }

                Object userIdObj = logMessage.get("userId");
                if (userIdObj != null) {
                    accessLog.setUserId(Long.valueOf(userIdObj.toString()));
                }

                accessLog.setCreatedAt(LocalDateTime.now());
                accessLogMapper.insert(accessLog);
            } else {
                log.debug("Access log received (no mapper configured): {}", logMessage);
            }
        } catch (Exception e) {
            log.error("Failed to persist access log: {}", logMessage, e);
            // Do NOT re-throw — access log loss is acceptable
        }
    }
}
