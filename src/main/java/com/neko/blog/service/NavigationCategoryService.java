package com.neko.blog.service;

import com.neko.blog.entity.NavigationCategory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface NavigationCategoryService extends IService<NavigationCategory> {
    List<NavigationCategory> getAllCategories();
    List<NavigationCategory> getEnabledCategories();
    NavigationCategory createCategory(NavigationCategory category);
    NavigationCategory updateCategory(Long id, NavigationCategory category);
    void deleteCategory(Long id);
}

