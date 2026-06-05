package com.neko.blog.service;

import java.util.List;

public interface ArticleTagService {
    /**
     * 设置文章标签
     */
    void setArticleTags(Long articleId, List<Long> tagIds);
    
    /**
     * 获取文章的所有标签ID
     */
    List<Long> getTagIdsByArticleId(Long articleId);
    
    /**
     * 删除文章的所有标签关联
     */
    void deleteByArticleId(Long articleId);
    
    /**
     * 更新标签的文章数量统计
     */
    void updateTagArticleCount(Long tagId);
}

