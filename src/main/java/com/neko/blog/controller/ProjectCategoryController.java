package com.neko.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neko.blog.common.Result;
import com.neko.blog.entity.ProjectCategory;
import com.neko.blog.mapper.ProjectCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/project-categories")
public class ProjectCategoryController {

    @Autowired private ProjectCategoryMapper mapper;

    @GetMapping
    public Result<List<ProjectCategory>> list() { return Result.success(mapper.selectList(new LambdaQueryWrapper<ProjectCategory>().orderByAsc(ProjectCategory::getSortOrder))); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ProjectCategory> create(@RequestBody ProjectCategory c) { mapper.insert(c); return Result.success(c); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ProjectCategory> update(@PathVariable Long id, @RequestBody ProjectCategory c) { c.setId(id); mapper.updateById(c); return Result.success(c); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) { mapper.deleteById(id); return Result.success(null); }
}
