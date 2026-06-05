package com.neko.blog.service.impl;

import com.neko.blog.entity.NavigationCategory;
import com.neko.blog.mapper.NavigationCategoryMapper;
import com.neko.blog.service.NavigationCategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NavigationCategoryServiceImpl extends ServiceImpl<NavigationCategoryMapper, NavigationCategory> implements NavigationCategoryService {
    
    @Override
    public List<NavigationCategory> getAllCategories() {
        LambdaQueryWrapper<NavigationCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(NavigationCategory::getSortOrder);
        wrapper.orderByAsc(NavigationCategory::getId);
        return list(wrapper);
    }
    
    @Override
    public List<NavigationCategory> getEnabledCategories() {
        LambdaQueryWrapper<NavigationCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NavigationCategory::getStatus, 1);
        wrapper.orderByAsc(NavigationCategory::getSortOrder);
        wrapper.orderByAsc(NavigationCategory::getId);
        return list(wrapper);
    }
    
    @Override
    public NavigationCategory createCategory(NavigationCategory category) {
        save(category);
        return category;
    }
    
    @Override
    public NavigationCategory updateCategory(Long id, NavigationCategory category) {
        category.setId(id);
        updateById(category);
        return category;
    }
    
    @Override
    public void deleteCategory(Long id) {
        removeById(id);
    }
}

