package com.neko.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neko.blog.common.Result;
import com.neko.blog.entity.*;
import com.neko.blog.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/featured")
public class FeaturedController {

    @Autowired private FeaturedMapper mapper;
    @Autowired private ArticleMapper articleMapper;
    @Autowired private ProjectMapper projectMapper;
    @Autowired private DocumentMapper documentMapper;
    @Autowired private NavigationMapper navigationMapper;

    @GetMapping("/{type}")
    public Result<List<Map<String,Object>>> getByType(@PathVariable String type) {
        List<Featured> list = mapper.selectList(new LambdaQueryWrapper<Featured>().eq(Featured::getItemType, type).orderByAsc(Featured::getSortOrder));
        List<Map<String,Object>> result = new ArrayList<>();
        for (Featured f : list) {
            Object item = null;
            if ("article".equals(type)) {
                Article a = articleMapper.selectById(f.getItemId());
                if (a != null && a.getStatus() == 1) item = a;
            } else if ("project".equals(type)) {
                Project p = projectMapper.selectById(f.getItemId());
                if (p != null && p.getStatus() == 1) item = p;
            } else if ("document".equals(type)) {
                Document d = documentMapper.selectById(f.getItemId());
                if (d != null && d.getStatus() == 1) item = d;
            } else if ("navigation".equals(type)) {
                Navigation n = navigationMapper.selectById(f.getItemId());
                if (n != null && n.getStatus() == 1) item = n;
            }
            if (item != null) {
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("featuredId", f.getId()); m.put("item", item);
                result.add(m);
            }
        }
        return Result.success(result);
    }

    @GetMapping("/ids/{type}")
    public Result<List<Long>> getIds(@PathVariable String type) {
        List<Featured> list = mapper.selectList(new LambdaQueryWrapper<Featured>().eq(Featured::getItemType, type));
        List<Long> ids = new ArrayList<>();
        for (Featured f : list) ids.add(f.getItemId());
        return Result.success(ids);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> save(@RequestBody Map<String,Object> body) {
        String type = (String) body.get("type");
        List<Integer> ids = (List<Integer>) body.get("ids");
        mapper.delete(new LambdaQueryWrapper<Featured>().eq(Featured::getItemType, type));
        int order = 0;
        for (Integer id : ids) {
            Featured f = new Featured();
            f.setItemType(type); f.setItemId(Long.valueOf(id)); f.setSortOrder(order++);
            mapper.insert(f);
        }
        return Result.success(null);
    }
}
