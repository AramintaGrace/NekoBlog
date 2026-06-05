package com.neko.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neko.blog.common.Result;
import com.neko.blog.entity.ArticleCategory;
import com.neko.blog.mapper.ArticleCategoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/article-categories")
public class ArticleCategoryController {

    @Autowired private ArticleCategoryMapper mapper;

    @GetMapping
    public Result<List<ArticleCategory>> list() { return Result.success(mapper.selectList(new LambdaQueryWrapper<ArticleCategory>().orderByAsc(ArticleCategory::getSortOrder))); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ArticleCategory> create(@RequestBody ArticleCategory c) { mapper.insert(c); return Result.success(c); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ArticleCategory> update(@PathVariable Long id, @RequestBody ArticleCategory c) { c.setId(id); mapper.updateById(c); return Result.success(c); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) { mapper.deleteById(id); return Result.success(null); }
}
