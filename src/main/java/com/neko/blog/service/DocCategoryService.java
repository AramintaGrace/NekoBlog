package com.neko.blog.service;

import com.neko.blog.entity.DocCategory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface DocCategoryService extends IService<DocCategory> {
    List<DocCategory> getAllCategories();
    DocCategory createCategory(DocCategory category);
    DocCategory updateCategory(Long id, DocCategory category);
    void deleteCategory(Long id);
    void updateDocCount(Long categoryId);
}

