package com.neko.blog.mapper;

import com.neko.blog.entity.ArticleTag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleTagMapper extends BaseMapper<ArticleTag> {
    /**
     * 根据文章ID获取标签ID列表
     */
    List<Long> getTagIdsByArticleId(@Param("articleId") Long articleId);
    
    /**
     * 根据标签ID获取文章ID列表
     */
    List<Long> getArticleIdsByTagId(@Param("tagId") Long tagId);
    
    /**
     * 删除文章的所有标签关联
     */
    void deleteByArticleId(@Param("articleId") Long articleId);
}

