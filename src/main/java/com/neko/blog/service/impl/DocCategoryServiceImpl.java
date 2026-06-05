package com.neko.blog.service.impl;

import com.neko.blog.entity.DocCategory;
import com.neko.blog.entity.Document;
import com.neko.blog.mapper.DocCategoryMapper;
import com.neko.blog.service.DocCategoryService;
import com.neko.blog.service.DocumentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocCategoryServiceImpl extends ServiceImpl<DocCategoryMapper, DocCategory> implements DocCategoryService {
    
    @Autowired
    @Lazy
    private DocumentService documentService;
    
    @Override
    public List<DocCategory> getAllCategories() {
        return list(new LambdaQueryWrapper<DocCategory>()
                .orderByAsc(DocCategory::getSortOrder)
                .orderByAsc(DocCategory::getId));
    }
    
    @Override
    public DocCategory createCategory(DocCategory category) {
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getDocCount() == null) {
            category.setDocCount(0);
        }
        save(category);
        return category;
    }
    
    @Override
    public DocCategory updateCategory(Long id, DocCategory category) {
        category.setId(id);
        updateById(category);
        return category;
    }
    
    @Override
    public void deleteCategory(Long id) {
        // 检查是否有子分类
        long childCount = count(new LambdaQueryWrapper<DocCategory>().eq(DocCategory::getParentId, id));
        if (childCount > 0) {
            throw new RuntimeException("该分类下存在子分类，无法删除");
        }
        
        // 检查是否有文档
        long docCount = documentService.count(new LambdaQueryWrapper<Document>().eq(Document::getCategoryId, id));
        if (docCount > 0) {
            throw new RuntimeException("该分类下存在文档，无法删除");
        }
        
        removeById(id);
    }
    
    @Override
    public void updateDocCount(Long categoryId) {
        long count = documentService.count(new LambdaQueryWrapper<Document>()
                .eq(Document::getCategoryId, categoryId)
                .ne(Document::getStatus, 2));
        
        DocCategory category = getById(categoryId);
        if (category != null) {
            category.setDocCount((int) count);
            updateById(category);
        }
    }
}

