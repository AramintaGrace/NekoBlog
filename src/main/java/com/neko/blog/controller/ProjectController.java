package com.neko.blog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neko.blog.common.Result;
import com.neko.blog.config.JwtConfig;
import com.neko.blog.dto.SearchResult;
import com.neko.blog.entity.Project;
import com.neko.blog.service.ProjectService;
import com.neko.blog.service.impl.ProjectSearchServiceImpl;
import com.neko.blog.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired private ProjectService projectService;
    @Autowired(required = false) private ProjectSearchServiceImpl projectSearchService;
    @Autowired private JwtConfig jwtConfig;

    @GetMapping
    public Result<IPage<Project>> list(
            @RequestParam(defaultValue="1") int current, @RequestParam(defaultValue="10") int size,
            @RequestParam(required=false) String category, @RequestParam(required=false) String keyword) {
        return Result.success(projectService.getPublishedProjects(new Page<>(current, size), category, keyword));
    }

    @GetMapping("/{id}")
    public Result<Project> detail(@PathVariable Long id) {
        Project p = projectService.getProjectDetail(id);
        return p != null ? Result.success(p) : Result.error(404, "不存在");
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Project> create(@RequestBody Project p, HttpServletRequest req) {
        Long uid = getUserId(req); if (uid == null) return Result.error("未登录");
        return Result.success(projectService.createProject(p, uid, null));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Project> update(@PathVariable Long id, @RequestBody Project p, HttpServletRequest req) {
        Long uid = getUserId(req); if (uid == null) return Result.error("未登录");
        return Result.success(projectService.updateProject(id, p, uid, null));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest req) {
        Long uid = getUserId(req); if (uid == null) return Result.error("未登录");
        projectService.deleteProject(id, uid); return Result.success(null);
    }

    @PostMapping("/{id}/like") public Result<Map<String,Object>> like(@PathVariable Long id) { Map<String,Object> r=new HashMap<>(); r.put("likeCount",projectService.likeProject(id)); return Result.success(r); }
    @DeleteMapping("/{id}/like") public Result<Map<String,Object>> unlike(@PathVariable Long id) { Map<String,Object> r=new HashMap<>(); r.put("likeCount",projectService.unlikeProject(id)); return Result.success(r); }
    @GetMapping("/popular") public Result<List<Project>> popular(@RequestParam(defaultValue="5") int limit) { return Result.success(projectService.getPopularProjects(limit)); }

    @GetMapping("/admin/all")
    public Result<IPage<Project>> adminAll( @RequestParam(defaultValue="1") int current, @RequestParam(defaultValue="10") int size,
            @RequestParam(required=false) String category, @RequestParam(required=false) String keyword, HttpServletRequest req) {
        Long uid = getUserId(req); if (uid == null) return Result.error("未登录");
        return Result.success(projectService.getAllProjects(new Page<>(current, size), category, keyword, uid));
    }

    @DeleteMapping("/admin/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String,Object>> batchDelete(@RequestBody Map<String,List<Long>> body, HttpServletRequest req) {
        Long uid = getUserId(req); if (uid == null) return Result.error("未登录");
        int c=0; for (Long id : body.get("ids")) { try { projectService.removeById(id); c++; } catch(Exception e){} }
        Map<String,Object> r=new HashMap<>(); r.put("deleted",c); return Result.success(r);
    }

    @GetMapping("/search")
    public Result<?> search(@RequestParam String keyword, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        if (projectSearchService == null) return Result.error("全文搜索功能未启用");
        try {
            org.springframework.data.domain.Page<SearchResult> results = projectSearchService.search(keyword, page, size);
            Map<String, Object> resp = new HashMap<>();
            resp.put("content", results.getContent()); resp.put("totalElements", results.getTotalElements());
            resp.put("totalPages", results.getTotalPages()); resp.put("number", results.getNumber()); resp.put("size", results.getSize());
            return Result.success(resp);
        } catch (Exception e) { e.printStackTrace(); return Result.error("搜索失败: " + e.getMessage()); }
    }

    @PostMapping("/admin/reindex")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String,Object>> reindex() {
        if (projectSearchService == null) return Result.error("全文搜索功能未启用");
        long count = projectSearchService.reindexAll();
        Map<String,Object> r = new HashMap<>(); r.put("indexedCount", count);
        return Result.success(r);
    }

    private Long getUserId(HttpServletRequest req) {
        try { String t=JwtUtil.getTokenFromRequest(req); if(t!=null&&!jwtConfig.isTokenExpired(t)){Claims cl=jwtConfig.parseToken(t);return cl.get("userId",Long.class);} } catch(Exception e){}
        return null;
    }
}
