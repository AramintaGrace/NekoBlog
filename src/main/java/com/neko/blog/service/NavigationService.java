package com.neko.blog.service;

import com.neko.blog.entity.Navigation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface NavigationService extends IService<Navigation> {
    List<Navigation> getEnabledNavigations();
    Map<String, List<Navigation>> getEnabledNavigationsByCategory();
    Navigation createNavigation(Navigation navigation);
    Navigation updateNavigation(Long id, Navigation navigation);
    void deleteNavigation(Long id);
}

