package com.neko.blog.service.impl;

import com.neko.blog.entity.Navigation;
import com.neko.blog.entity.NavigationCategory;
import com.neko.blog.entity.NavigationTag;
import com.neko.blog.entity.NavigationTagLink;
import com.neko.blog.mapper.NavigationMapper;
import com.neko.blog.mapper.NavigationTagLinkMapper;
import com.neko.blog.mapper.NavigationTagMapper;
import com.neko.blog.service.NavigationCategoryService;
import com.neko.blog.service.NavigationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NavigationServiceImpl extends ServiceImpl<NavigationMapper, Navigation> implements NavigationService {

    @Autowired
    private NavigationCategoryService navigationCategoryService;

    @Autowired
    private NavigationTagLinkMapper navigationTagLinkMapper;

    @Autowired
    private NavigationTagMapper navigationTagMapper;

    @Override
    public List<Navigation> getEnabledNavigations() {
        LambdaQueryWrapper<Navigation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Navigation::getStatus, 1);
        wrapper.orderByAsc(Navigation::getCategoryId);
        wrapper.orderByAsc(Navigation::getSortOrder);
        wrapper.orderByAsc(Navigation::getId);
        List<Navigation> navigations = list(wrapper);
        loadTags(navigations);
        return navigations;
    }

    @Override
    public Map<String, List<Navigation>> getEnabledNavigationsByCategory() {
        List<Navigation> navigations = getEnabledNavigations();
        List<NavigationCategory> categories = navigationCategoryService.getEnabledCategories();

        Map<Long, String> categoryMap = new HashMap<>();
        for (NavigationCategory category : categories) {
            categoryMap.put(category.getId(), category.getName());
        }

        Map<String, List<Navigation>> result = new LinkedHashMap<>();

        Map<Long, List<Navigation>> grouped = navigations.stream()
                .collect(Collectors.groupingBy(
                    nav -> nav.getCategoryId() != null ? nav.getCategoryId() : 0L,
                    LinkedHashMap::new,
                    Collectors.toList()
                ));

        grouped.forEach((categoryId, navList) -> {
            navList.sort(Comparator
                .comparing(Navigation::getSortOrder)
                .thenComparing(Navigation::getId));

            String categoryName = categoryId == 0L ? "未分类" : categoryMap.getOrDefault(categoryId, "未分类");
            result.put(categoryName, navList);
        });

        if (result.containsKey("未分类")) {
            List<Navigation> uncategorized = result.remove("未分类");
            result.put("未分类", uncategorized);
        }

        return result;
    }

    @Override
    public Navigation createNavigation(Navigation navigation) {
        List<Long> tagIds = navigation.getTagIds();
        save(navigation);
        if (tagIds != null && !tagIds.isEmpty()) {
            saveTagLinks(navigation.getId(), tagIds);
        }
        return navigation;
    }

    @Override
    public Navigation updateNavigation(Long id, Navigation navigation) {
        navigation.setId(id);
        updateById(navigation);
        List<Long> tagIds = navigation.getTagIds();
        if (tagIds != null) {
            navigationTagLinkMapper.delete(
                new LambdaQueryWrapper<NavigationTagLink>()
                    .eq(NavigationTagLink::getNavigationId, id));
            if (!tagIds.isEmpty()) {
                saveTagLinks(id, tagIds);
            }
        }
        return navigation;
    }

    @Override
    public void deleteNavigation(Long id) {
        navigationTagLinkMapper.delete(
            new LambdaQueryWrapper<NavigationTagLink>()
                .eq(NavigationTagLink::getNavigationId, id));
        removeById(id);
    }

    private void loadTags(List<Navigation> navigations) {
        if (navigations == null || navigations.isEmpty()) return;

        List<Long> navIds = navigations.stream()
                .map(Navigation::getId)
                .collect(Collectors.toList());

        List<NavigationTagLink> allLinks = navigationTagLinkMapper.selectList(
            new LambdaQueryWrapper<NavigationTagLink>()
                .in(NavigationTagLink::getNavigationId, navIds));

        if (allLinks.isEmpty()) return;

        List<Long> allTagIds = allLinks.stream()
                .map(NavigationTagLink::getTagId)
                .distinct()
                .collect(Collectors.toList());
        List<NavigationTag> allTags = navigationTagMapper.selectBatchIds(allTagIds);
        Map<Long, NavigationTag> tagMap = allTags.stream()
                .collect(Collectors.toMap(NavigationTag::getId, t -> t));

        Map<Long, List<Long>> navToTagIds = allLinks.stream()
                .collect(Collectors.groupingBy(
                    NavigationTagLink::getNavigationId,
                    Collectors.mapping(NavigationTagLink::getTagId, Collectors.toList())));

        for (Navigation nav : navigations) {
            List<Long> tagIds = navToTagIds.get(nav.getId());
            if (tagIds != null) {
                nav.setTagIds(tagIds);
                nav.setTags(tagIds.stream()
                        .map(tagMap::get)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()));
            }
        }
    }

    private void saveTagLinks(Long navigationId, List<Long> tagIds) {
        for (Long tagId : tagIds) {
            NavigationTagLink link = new NavigationTagLink();
            link.setNavigationId(navigationId);
            link.setTagId(tagId);
            navigationTagLinkMapper.insert(link);
        }
    }
}
