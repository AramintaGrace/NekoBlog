package com.neko.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neko.blog.config.RabbitMQConfig;
import com.neko.blog.entity.Project;
import com.neko.blog.mapper.ProjectMapper;
import com.neko.blog.service.MarkdownService;
import com.neko.blog.service.ProjectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Autowired private MarkdownService markdownService;
    @Autowired private RabbitTemplate rabbitTemplate;

    @Override
    public IPage<Project> getPublishedProjects(Page<Project> page, String category, String keyword) {
        LambdaQueryWrapper<Project> w = new LambdaQueryWrapper<>();
        w.eq(Project::getStatus, 1);
        if (category != null && !category.isEmpty()) w.eq(Project::getCategory, category);
        if (keyword != null && !keyword.isEmpty()) w.and(q -> q.like(Project::getTitle, keyword).or().like(Project::getSummary, keyword));
        w.orderByDesc(Project::getIsTop).orderByDesc(Project::getPublishedAt);
        return page(page, w);
    }

    @Override
    public IPage<Project> getAllProjects(Page<Project> page, String category, String keyword, Long authorId) {
        LambdaQueryWrapper<Project> w = new LambdaQueryWrapper<>();
        w.ne(Project::getStatus, 2);
        if (authorId != null) w.eq(Project::getAuthorId, authorId);
        if (category != null && !category.isEmpty()) w.eq(Project::getCategory, category);
        if (keyword != null && !keyword.isEmpty()) w.and(q -> q.like(Project::getTitle, keyword).or().like(Project::getSummary, keyword));
        w.orderByDesc(Project::getIsTop).orderByDesc(Project::getUpdatedAt);
        return page(page, w);
    }

    @Override
    public Project getProjectDetail(Long id) {
        Project p = getById(id);
        if (p != null && p.getStatus() == 1) {
            p.setViewCount(p.getViewCount() + 1);
            updateById(p);
        }
        return p;
    }

    @Override
    @Transactional
    public Project createProject(Project project, Long authorId, List<Long> tagIds) {
        project.setAuthorId(authorId);
        if (project.getStatus() == null) project.setStatus(0);
        if (project.getViewCount() == null) project.setViewCount(0);
        if (project.getLikeCount() == null) project.setLikeCount(0);
        if (project.getContent() != null && !project.getContent().isEmpty()) {
            project.setHtmlContent(markdownService.markdownToHtml(project.getContent()));
            if (project.getSummary() == null || project.getSummary().isEmpty()) {
                String c = project.getContent().replaceAll("#{1,6}\\s*", "").replaceAll("[*_~>`\\[\\]()]", "").trim();
                project.setSummary(c.substring(0, Math.min(c.length(), 150)));
            }
        }
        if (project.getStatus() == 1 && project.getPublishedAt() == null) project.setPublishedAt(LocalDateTime.now());
        save(project);
        syncToES(project);
        return project;
    }

    @Override
    @Transactional
    public Project updateProject(Long id, Project project, Long userId, List<Long> tagIds) {
        Project existing = getById(id);
        if (existing == null || !existing.getAuthorId().equals(userId)) throw new RuntimeException("无权修改");
        project.setId(id);
        if (project.getContent() != null && !project.getContent().isEmpty()) {
            project.setHtmlContent(markdownService.markdownToHtml(project.getContent()));
            if (project.getSummary() == null || project.getSummary().isEmpty()) {
                String c = project.getContent().replaceAll("#{1,6}\\s*", "").replaceAll("[*_~>`\\[\\]()]", "").trim();
                project.setSummary(c.substring(0, Math.min(c.length(), 150)));
            }
        }
        if (project.getStatus() != null && project.getStatus() == 1 && existing.getStatus() != 1) project.setPublishedAt(LocalDateTime.now());
        updateById(project);
        syncToES(project);
        return project;
    }

    @Override
    public void deleteProject(Long id, Long userId) {
        Project p = getById(id);
        if (p == null || !p.getAuthorId().equals(userId)) throw new RuntimeException("无权删除");
        removeById(id);
    }

    @Override public int likeProject(Long id) { Project p = getById(id); p.setLikeCount((p.getLikeCount()==null?0:p.getLikeCount())+1); updateById(p); return p.getLikeCount(); }
    @Override public int unlikeProject(Long id) { Project p = getById(id); int c = Math.max(0,(p.getLikeCount()==null?0:p.getLikeCount())-1); p.setLikeCount(c); updateById(p); return c; }
    @Override public List<Project> getPopularProjects(int limit) { return list(new LambdaQueryWrapper<Project>().eq(Project::getStatus,1).orderByDesc(Project::getViewCount).last("LIMIT "+limit)); }

    private void syncToES(Project p) {
        try { rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_ARTICLE, RabbitMQConfig.RK_PROJECT_SYNC, p); } catch (Exception e) { log.error("MQ error: {}", e.getMessage()); }
    }
}
