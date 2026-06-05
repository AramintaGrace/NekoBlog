package com.neko.blog.service.impl;

import com.neko.blog.controller.StatisticsController.DashboardStats;
import com.neko.blog.entity.Article;
import com.neko.blog.entity.Project;
import com.neko.blog.mapper.*;
import com.neko.blog.service.StatisticsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired private ArticleMapper articleMapper;
    @Autowired private DocumentMapper documentMapper;
    @Autowired private TagMapper tagMapper;
    @Autowired private NavigationMapper navigationMapper;
    @Autowired private ProjectMapper projectMapper;

    @Override
    public DashboardStats getDashboardStats(Long userId) {
        DashboardStats stats = new DashboardStats();
        LambdaQueryWrapper<Article> w = new LambdaQueryWrapper<>();
        w.ne(Article::getStatus, 2);
        if (userId != null) w.eq(Article::getAuthorId, userId);
        stats.setArticleCount(articleMapper.selectCount(w));

        LambdaQueryWrapper<Article> pw = new LambdaQueryWrapper<>();
        pw.eq(Article::getStatus, 1);
        if (userId != null) pw.eq(Article::getAuthorId, userId);
        stats.setPublishedArticleCount(articleMapper.selectCount(pw));

        LambdaQueryWrapper<Article> dw = new LambdaQueryWrapper<>();
        dw.eq(Article::getStatus, 0);
        if (userId != null) dw.eq(Article::getAuthorId, userId);
        stats.setDraftArticleCount(articleMapper.selectCount(dw));

        pw.select(Article::getViewCount);
        long views = articleMapper.selectList(pw).stream()
                .mapToLong(a -> a.getViewCount() != null ? a.getViewCount() : 0L).sum();
        stats.setViewCount(views);
        return stats;
    }

    @Override
    public Map<String, Object> getSystemOverview() {
        Map<String, Object> overview = new LinkedHashMap<>();

        // Entity counts
        overview.put("articleCount", articleMapper.selectCount(new LambdaQueryWrapper<Article>().ne(Article::getStatus, 2)));
        overview.put("publishedArticleCount", articleMapper.selectCount(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 1)));
        overview.put("draftArticleCount", articleMapper.selectCount(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 0)));
        overview.put("documentCount", documentMapper.selectCount(null));
        overview.put("tagCount", tagMapper.selectCount(null));
        overview.put("navigationCount", navigationMapper.selectCount(null));

        // Project counts
        overview.put("projectCount", projectMapper.selectCount(new LambdaQueryWrapper<Project>().ne(Project::getStatus, 2)));
        overview.put("publishedProjectCount", projectMapper.selectCount(new LambdaQueryWrapper<Project>().eq(Project::getStatus, 1)));
        overview.put("draftProjectCount", projectMapper.selectCount(new LambdaQueryWrapper<Project>().eq(Project::getStatus, 0)));

        // Total views (articles + projects)
        long articleViews = articleMapper.selectList(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 1).select(Article::getViewCount))
                .stream().mapToLong(a -> a.getViewCount() != null ? a.getViewCount() : 0L).sum();
        overview.put("totalViews", articleViews);

        long projectViews = projectMapper.selectList(new LambdaQueryWrapper<Project>().eq(Project::getStatus, 1).select(Project::getViewCount))
                .stream().mapToLong(p -> p.getViewCount() != null ? p.getViewCount() : 0L).sum();
        overview.put("projectTotalViews", projectViews);

        // Total likes (articles + projects)
        long articleLikes = articleMapper.selectList(new LambdaQueryWrapper<Article>().eq(Article::getStatus, 1).select(Article::getLikeCount))
                .stream().mapToLong(a -> a.getLikeCount() != null ? a.getLikeCount() : 0L).sum();
        overview.put("totalLikes", articleLikes);

        long projectLikes = projectMapper.selectList(new LambdaQueryWrapper<Project>().eq(Project::getStatus, 1).select(Project::getLikeCount))
                .stream().mapToLong(p -> p.getLikeCount() != null ? p.getLikeCount() : 0L).sum();
        overview.put("projectTotalLikes", projectLikes);

        return overview;
    }
}
