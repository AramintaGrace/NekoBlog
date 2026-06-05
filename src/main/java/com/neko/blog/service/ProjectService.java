package com.neko.blog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.neko.blog.entity.Project;
import java.util.List;

public interface ProjectService extends IService<Project> {
    IPage<Project> getPublishedProjects(Page<Project> page, String category, String keyword);
    IPage<Project> getAllProjects(Page<Project> page, String category, String keyword, Long authorId);
    Project getProjectDetail(Long id);
    Project createProject(Project project, Long authorId, List<Long> tagIds);
    Project updateProject(Long id, Project project, Long userId, List<Long> tagIds);
    void deleteProject(Long id, Long userId);
    int likeProject(Long id);
    int unlikeProject(Long id);
    List<Project> getPopularProjects(int limit);
}
