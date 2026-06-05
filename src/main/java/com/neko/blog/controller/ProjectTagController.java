package com.neko.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neko.blog.common.Result;
import com.neko.blog.entity.*;
import com.neko.blog.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/project-tags")
public class ProjectTagController {

    @Autowired private ProjectTagMapper tagMapper;
    @Autowired private ProjectTagLinkMapper linkMapper;

    @GetMapping
    public Result<List<ProjectTag>> list() { return Result.success(tagMapper.selectList(new LambdaQueryWrapper<ProjectTag>().orderByAsc(ProjectTag::getSortOrder))); }

    @PostMapping @PreAuthorize("hasRole('ADMIN')")
    public Result<ProjectTag> create(@RequestBody ProjectTag t) { tagMapper.insert(t); return Result.success(t); }

    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Result<ProjectTag> update(@PathVariable Long id, @RequestBody ProjectTag t) { t.setId(id); tagMapper.updateById(t); return Result.success(t); }

    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) { linkMapper.delete(new LambdaQueryWrapper<ProjectTagLink>().eq(ProjectTagLink::getTagId, id)); tagMapper.deleteById(id); return Result.success(null); }

    @GetMapping("/project/{projectId}")
    public Result<List<Long>> getProjectTags(@PathVariable Long projectId) {
        List<ProjectTagLink> links = linkMapper.selectList(new LambdaQueryWrapper<ProjectTagLink>().eq(ProjectTagLink::getProjectId, projectId));
        return Result.success(links.stream().map(ProjectTagLink::getTagId).collect(Collectors.toList()));
    }

    @PostMapping("/link") @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> addLink(@RequestBody Map<String, Long> body) {
        ProjectTagLink link = new ProjectTagLink();
        link.setProjectId(body.get("projectId"));
        link.setTagId(body.get("tagId"));
        linkMapper.insert(link);
        return Result.success(null);
    }

    @DeleteMapping("/link/{projectId}/{tagId}") @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> removeLink(@PathVariable Long projectId, @PathVariable Long tagId) {
        linkMapper.delete(new LambdaQueryWrapper<ProjectTagLink>()
                .eq(ProjectTagLink::getProjectId, projectId)
                .eq(ProjectTagLink::getTagId, tagId));
        return Result.success(null);
    }
}
