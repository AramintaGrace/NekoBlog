package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.entity.Tag;
import com.neko.blog.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@io.swagger.v3.oas.annotations.tags.Tag(name = "标签接口")
@RestController
@RequestMapping("/api/tags")
public class TagController {
    
    @Autowired
    private TagService tagService;
    
    @Operation(summary = "获取所有标签")
    @GetMapping
    public Result<List<Tag>> getAllTags() {
        List<Tag> tags = tagService.getAllTags();
        return Result.success(tags);
    }
    
    @Operation(summary = "创建标签")
    @PostMapping
    public Result<Tag> createTag(@RequestBody Tag tag) {
        Tag created = tagService.createTag(tag);
        return Result.success(created);
    }
    
    @Operation(summary = "更新标签")
    @PutMapping("/{id}")
    public Result<Tag> updateTag(@PathVariable Long id, @RequestBody Tag tag) {
        Tag updated = tagService.updateTag(id, tag);
        return Result.success(updated);
    }
    
    @Operation(summary = "删除标签")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success(null);
    }
}

