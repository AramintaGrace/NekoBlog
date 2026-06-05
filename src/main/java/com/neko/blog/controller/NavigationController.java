package com.neko.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neko.blog.common.Result;
import com.neko.blog.entity.Navigation;
import com.neko.blog.entity.NavigationTagLink;
import com.neko.blog.mapper.NavigationTagLinkMapper;
import com.neko.blog.service.NavigationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "导航接口")
@RestController
@RequestMapping("/api/navigations")
public class NavigationController {

    @Autowired
    private NavigationService navigationService;

    @Autowired
    private NavigationTagLinkMapper navigationTagLinkMapper;

    @Operation(summary = "获取启用的导航列表（公开）")
    @GetMapping("/public")
    public Result<List<Navigation>> getPublicNavigations() {
        List<Navigation> navigations = navigationService.getEnabledNavigations();
        return Result.success(navigations);
    }

    @Operation(summary = "获取按分类分组的导航列表（公开）")
    @GetMapping("/public/categories")
    public Result<Map<String, List<Navigation>>> getPublicNavigationsByCategory() {
        Map<String, List<Navigation>> navigations = navigationService.getEnabledNavigationsByCategory();
        return Result.success(navigations);
    }


    @Operation(summary = "获取所有导航（管理后台）")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Navigation>> getAllNavigations() {
        List<Navigation> navigations = navigationService.list();
        List<Long> navIds = navigations.stream().map(Navigation::getId).collect(Collectors.toList());
        if (!navIds.isEmpty()) {
            List<NavigationTagLink> allLinks = navigationTagLinkMapper.selectList(
                new LambdaQueryWrapper<NavigationTagLink>().in(NavigationTagLink::getNavigationId, navIds));
            Map<Long, List<Long>> navToTagIds = allLinks.stream()
                .collect(Collectors.groupingBy(
                    NavigationTagLink::getNavigationId,
                    Collectors.mapping(NavigationTagLink::getTagId, Collectors.toList())));
            for (Navigation nav : navigations) {
                List<Long> tagIds = navToTagIds.get(nav.getId());
                nav.setTagIds(tagIds != null ? tagIds : Collections.emptyList());
            }
        }
        return Result.success(navigations);
    }

    @Operation(summary = "创建导航")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Navigation> createNavigation(@RequestBody Navigation navigation) {
        Navigation created = navigationService.createNavigation(navigation);
        return Result.success(created);
    }

    @Operation(summary = "更新导航")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Navigation> updateNavigation(@PathVariable Long id, @RequestBody Navigation navigation) {
        Navigation updated = navigationService.updateNavigation(id, navigation);
        return Result.success(updated);
    }

    @Operation(summary = "批量删除导航（管理员）")
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> batchDelete(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) return Result.error("请选择要删除的导航");
        int count = 0;
        for (Long id : ids) {
            try { navigationService.deleteNavigation(id); count++; }
            catch (Exception e) { e.printStackTrace(); }
        }
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("deleted", count);
        return Result.success(result);
    }
}
