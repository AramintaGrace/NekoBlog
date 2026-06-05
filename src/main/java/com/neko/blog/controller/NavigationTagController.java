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
@RequestMapping("/api/navigation-tags")
public class NavigationTagController {

    @Autowired private NavigationTagMapper tagMapper;
    @Autowired private NavigationTagLinkMapper linkMapper;

    @GetMapping
    public Result<List<NavigationTag>> list() { return Result.success(tagMapper.selectList(new LambdaQueryWrapper<NavigationTag>().orderByAsc(NavigationTag::getSortOrder))); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<NavigationTag> create(@RequestBody NavigationTag t) { tagMapper.insert(t); return Result.success(t); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<NavigationTag> update(@PathVariable Long id, @RequestBody NavigationTag t) { t.setId(id); tagMapper.updateById(t); return Result.success(t); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) { linkMapper.delete(new LambdaQueryWrapper<NavigationTagLink>().eq(NavigationTagLink::getTagId, id)); tagMapper.deleteById(id); return Result.success(null); }

    @GetMapping("/nav/{navigationId}")
    public Result<List<Long>> getTags(@PathVariable Long navigationId) {
        List<NavigationTagLink> links = linkMapper.selectList(new LambdaQueryWrapper<NavigationTagLink>().eq(NavigationTagLink::getNavigationId, navigationId));
        return Result.success(links.stream().map(NavigationTagLink::getTagId).collect(Collectors.toList()));
    }

    @PostMapping("/link")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> addLink(@RequestBody Map<String, Long> body) {
        NavigationTagLink link = new NavigationTagLink();
        link.setNavigationId(body.get("navigationId"));
        link.setTagId(body.get("tagId"));
        linkMapper.insert(link);
        return Result.success(null);
    }

    @DeleteMapping("/link/{navigationId}/{tagId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> removeLink(@PathVariable Long navigationId, @PathVariable Long tagId) {
        linkMapper.delete(new LambdaQueryWrapper<NavigationTagLink>()
                .eq(NavigationTagLink::getNavigationId, navigationId)
                .eq(NavigationTagLink::getTagId, tagId));
        return Result.success(null);
    }
}
