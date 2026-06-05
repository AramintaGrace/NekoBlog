package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.entity.DocCategory;
import com.neko.blog.service.DocCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "文档分类接口")
@RestController
@RequestMapping("/api/doc-categories")
public class DocCategoryController {
    
    @Autowired
    private DocCategoryService docCategoryService;
    
    @Operation(summary = "获取所有文档分类")
    @GetMapping
    public Result<List<DocCategory>> getAllCategories() {
        List<DocCategory> categories = docCategoryService.getAllCategories();
        return Result.success(categories);
    }
    
    @Operation(summary = "创建文档分类")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DocCategory> createCategory(@RequestBody DocCategory category) {
        DocCategory created = docCategoryService.createCategory(category);
        return Result.success(created);
    }
    
    @Operation(summary = "更新文档分类")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DocCategory> updateCategory(@PathVariable Long id, @RequestBody DocCategory category) {
        DocCategory updated = docCategoryService.updateCategory(id, category);
        return Result.success(updated);
    }
    
    @Operation(summary = "删除文档分类")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        docCategoryService.deleteCategory(id);
        return Result.success(null);
    }
}

