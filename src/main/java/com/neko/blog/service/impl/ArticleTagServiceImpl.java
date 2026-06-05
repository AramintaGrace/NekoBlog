package com.neko.blog.service.impl;

import com.neko.blog.entity.ArticleTag;
import com.neko.blog.entity.Tag;
import com.neko.blog.mapper.ArticleTagMapper;
import com.neko.blog.service.ArticleTagService;
import com.neko.blog.service.TagService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleTagServiceImpl implements ArticleTagService {
    
    @Autowired
    private ArticleTagMapper articleTagMapper;
    
    @Autowired
    private TagService tagService;
    
    @Override
    @Transactional
    public void setArticleTags(Long articleId, List<Long> tagIds) {
        // 删除原有的标签关联
        deleteByArticleId(articleId);
        
        // 添加新的标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                ArticleTag articleTag = new ArticleTag();
                articleTag.setArticleId(articleId);
                articleTag.setTagId(tagId);
                articleTag.setCreatedAt(LocalDateTime.now());
                articleTagMapper.insert(articleTag);
            }
            
            // 更新标签的文章数量
            for (Long tagId : tagIds) {
                updateTagArticleCount(tagId);
            }
        }
    }
    
    @Override
    public List<Long> getTagIdsByArticleId(Long articleId) {
        return articleTagMapper.getTagIdsByArticleId(articleId);
    }
    
    @Override
    @Transactional
    public void deleteByArticleId(Long articleId) {
        // 获取要删除的标签ID，用于更新统计
        List<Long> tagIds = getTagIdsByArticleId(articleId);
        
        // 删除关联
        articleTagMapper.deleteByArticleId(articleId);
        
        // 更新标签的文章数量
        for (Long tagId : tagIds) {
            updateTagArticleCount(tagId);
        }
    }
    
    @Override
    public void updateTagArticleCount(Long tagId) {
        Tag tag = tagService.getById(tagId);
        if (tag != null) {
            LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ArticleTag::getTagId, tagId);
            long count = articleTagMapper.selectCount(wrapper);
            tag.setArticleCount((int) count);
            tagService.updateById(tag);
        }
    }
}

