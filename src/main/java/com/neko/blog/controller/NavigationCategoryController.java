package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.entity.NavigationCategory;
import com.neko.blog.service.NavigationCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "导航分类接口")
@RestController
@RequestMapping("/api/navigation-categories")
public class NavigationCategoryController {
    
    @Autowired
    private NavigationCategoryService navigationCategoryService;
    
    @Operation(summary = "获取所有分类（公开）")
    @GetMapping("/public")
    public Result<List<NavigationCategory>> getPublicCategories() {
        List<NavigationCategory> categories = navigationCategoryService.getEnabledCategories();
        return Result.success(categories);
    }
    
    @Operation(summary = "获取所有分类")
    @GetMapping
    public Result<List<NavigationCategory>> getAllCategories() {
        List<NavigationCategory> categories = navigationCategoryService.getAllCategories();
        return Result.success(categories);
    }
    
    @Operation(summary = "创建分类")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<NavigationCategory> createCategory(@RequestBody NavigationCategory category) {
        NavigationCategory created = navigationCategoryService.createCategory(category);
        return Result.success(created);
    }
    
    @Operation(summary = "更新分类")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<NavigationCategory> updateCategory(@PathVariable Long id, @RequestBody NavigationCategory category) {
        NavigationCategory updated = navigationCategoryService.updateCategory(id, category);
        return Result.success(updated);
    }
    
    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        navigationCategoryService.deleteCategory(id);
        return Result.success(null);
    }
}

