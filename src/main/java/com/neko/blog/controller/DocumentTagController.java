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
@RequestMapping("/api/document-tags")
public class DocumentTagController {

    @Autowired private DocumentTagMapper tagMapper;
    @Autowired private DocumentTagLinkMapper linkMapper;

    @GetMapping
    public Result<List<DocumentTag>> list() { return Result.success(tagMapper.selectList(new LambdaQueryWrapper<DocumentTag>().orderByAsc(DocumentTag::getSortOrder))); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DocumentTag> create(@RequestBody DocumentTag t) { tagMapper.insert(t); return Result.success(t); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DocumentTag> update(@PathVariable Long id, @RequestBody DocumentTag t) { t.setId(id); tagMapper.updateById(t); return Result.success(t); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) { linkMapper.delete(new LambdaQueryWrapper<DocumentTagLink>().eq(DocumentTagLink::getTagId, id)); tagMapper.deleteById(id); return Result.success(null); }

    @GetMapping("/document/{documentId}")
    public Result<List<Long>> getDocumentTags(@PathVariable Long documentId) {
        List<DocumentTagLink> links = linkMapper.selectList(new LambdaQueryWrapper<DocumentTagLink>().eq(DocumentTagLink::getDocumentId, documentId));
        return Result.success(links.stream().map(DocumentTagLink::getTagId).collect(Collectors.toList()));
    }
}
