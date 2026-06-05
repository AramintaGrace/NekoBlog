package com.neko.blog.service;

import com.neko.blog.controller.StatisticsController.DashboardStats;
import java.util.Map;

public interface StatisticsService {
    DashboardStats getDashboardStats(Long userId);
    Map<String, Object> getSystemOverview();
}

