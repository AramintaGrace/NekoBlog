package com.neko.blog.mq;

import com.neko.blog.config.RabbitMQConfig;
import com.neko.blog.entity.Project;
import com.neko.blog.service.impl.ProjectSearchServiceImpl;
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
public class ProjectSyncConsumer {
    @Autowired private ProjectSearchServiceImpl searchService;
    @Autowired private ObjectMapper objectMapper;

    @RabbitListener(queues = "blog.project.sync.queue")
    public void handle(Map<String, Object> msg) {
        try {
            if ("delete".equals(msg.get("action")) && msg.containsKey("projectId")) {
                searchService.deleteProject(Long.valueOf(msg.get("projectId").toString()));
                return;
            }
            Project p = objectMapper.convertValue(msg, Project.class);
            if (p.getStatus() != null && p.getStatus() == 1) searchService.indexProject(p);
            else if (p.getId() != null) searchService.deleteProject(p.getId());
        } catch (Exception e) { log.error("Project sync error", e); throw e; }
    }
}
