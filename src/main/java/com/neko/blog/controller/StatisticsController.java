package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.config.JwtConfig;
import com.neko.blog.service.DockerService;
import com.neko.blog.service.StatisticsService;
import com.neko.blog.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "统计接口")
@RestController
@RequestMapping("/api/admin/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private DockerService dockerService;

    @Autowired
    private JwtConfig jwtConfig;

    @Operation(summary = "获取仪表盘统计数据")
    @GetMapping("/dashboard")
    public Result<DashboardStats> getDashboardStats(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) return Result.error("未登录或登录已过期");
        return Result.success(statisticsService.getDashboardStats(userId));
    }

    @Operation(summary = "获取系统全览")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) return Result.error("未登录或登录已过期");
        return Result.success(statisticsService.getSystemOverview());
    }

    @Operation(summary = "获取 Docker 容器状态")
    @GetMapping("/docker-status")
    public Result<List<Map<String, String>>> getDockerStatus(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) return Result.error("未登录或登录已过期");
        return Result.success(dockerService.getContainerStatuses());
    }

    private Long getUserId(HttpServletRequest request) {
        try {
            String token = JwtUtil.getTokenFromRequest(request);
            if (token != null && !jwtConfig.isTokenExpired(token)) {
                Claims claims = jwtConfig.parseToken(token);
                return claims.get("userId", Long.class);
            }
        } catch (Exception e) {}
        return null;
    }

    @Data
    public static class DashboardStats {
        private Long articleCount;
        private Long viewCount;
        private Long publishedArticleCount;
        private Long draftArticleCount;
    }
}
