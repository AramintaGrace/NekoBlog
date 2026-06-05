package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.config.JwtConfig;
import com.neko.blog.entity.Profile;
import com.neko.blog.entity.User;
import com.neko.blog.service.ProfileService;
import com.neko.blog.service.UserService;
import com.neko.blog.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "个人信息接口")
@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    
    @Autowired
    private ProfileService profileService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtConfig jwtConfig;
    
    @Operation(summary = "获取博主信息（公开接口）")
    @GetMapping("/owner")
    public Result<BlogOwnerInfo> getBlogOwnerInfo() {
        // 获取管理员（博主）的信息
        User admin = userService.list().stream()
                .filter(u -> "ADMIN".equals(u.getRole()))
                .findFirst()
                .orElse(null);
        
        if (admin == null) {
            return Result.error("未找到博主信息");
        }
        
        Profile profile = profileService.getProfileByUserId(admin.getId());
        
        BlogOwnerInfo info = new BlogOwnerInfo();
        info.setNickname(admin.getNickname());
        info.setAvatarUrl(admin.getAvatarUrl());
        info.setEmail(profile != null ? profile.getEmail() : admin.getUsername());
        info.setIntroduction(profile != null ? profile.getIntroduction() : "");
        info.setGithubUrl(profile != null ? profile.getGithubUrl() : "");
        info.setLocation(profile != null ? profile.getLocation() : "");
        
        return Result.success(info);
    }
    
    @Operation(summary = "获取当前用户个人信息")
    @GetMapping
    public Result<Profile> getProfile(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error("未登录");
        }
        Profile profile = profileService.getProfileByUserId(userId);
        return Result.success(profile);
    }
    
    @Operation(summary = "更新个人信息")
    @PutMapping
    public Result<Profile> updateProfile(@RequestBody Profile profile, HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error("未登录");
        }
        Profile updated = profileService.saveOrUpdateProfile(userId, profile);

        // Sync avatarUrl to User entity so public site shows the uploaded avatar
        if (updated.getAvatarUrl() != null && !updated.getAvatarUrl().isEmpty()) {
            User user = userService.getById(userId);
            if (user != null) {
                user.setAvatarUrl(updated.getAvatarUrl());
                userService.updateById(user);
            }
        }

        return Result.success(updated);
    }
    
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/user")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error("未登录");
        }
        User user = userService.getById(userId);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return Result.success(user);
    }
    
    @Operation(summary = "更新用户基本信息")
    @PutMapping("/user")
    public Result<User> updateUser(@RequestBody User user, HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error("未登录");
        }
        User existing = userService.getById(userId);
        if (existing == null) {
            return Result.error("用户不存在");
        }
        
        // 只允许更新特定字段（username 现存储邮箱）
        if (user.getNickname() != null) {
            existing.setNickname(user.getNickname());
        }
        if (user.getAvatarUrl() != null) {
            existing.setAvatarUrl(user.getAvatarUrl());
        }
        // 允许修改邮箱（username 字段），但需验证格式
        if (user.getUsername() != null && !user.getUsername().trim().isEmpty()) {
            String newEmail = user.getUsername().trim();
            if (!newEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                return Result.error("邮箱格式不正确");
            }
            // 检查是否与其他用户重复
            User byName = userService.findByUsername(newEmail);
            if (byName != null && !byName.getId().equals(userId)) {
                return Result.error("该邮箱已被其他账号使用");
            }
            existing.setUsername(newEmail);
        }

        userService.updateById(existing);
        existing.setPassword(null); // 不返回密码
        return Result.success(existing);
    }
    
    @Operation(summary = "获取关于我内容（公开）")
    @GetMapping("/about")
    public Result<String> getAbout() {
        User admin = userService.list().stream().filter(u -> "ADMIN".equals(u.getRole())).findFirst().orElse(null);
        if (admin == null) return Result.error("未找到博主");
        Profile profile = profileService.getProfileByUserId(admin.getId());
        return Result.success(profile != null ? profile.getAboutContent() : "");
    }

    @Operation(summary = "更新关于我内容（管理员）")
    @PutMapping("/about")
    public Result<Void> updateAbout(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) return Result.error("未登录");
        Profile profile = profileService.getProfileByUserId(userId);
        if (profile == null) {
            profile = new Profile();
            profile.setUserId(userId);
        }
        profile.setAboutContent(body.get("content"));
        profileService.saveOrUpdateProfile(userId, profile);
        return Result.success(null);
    }

    private Long getUserId(HttpServletRequest request) {
        String token = JwtUtil.getTokenFromRequest(request);
        if (token != null && !jwtConfig.isTokenExpired(token)) {
            try {
                var claims = jwtConfig.parseToken(token);
                return claims.get("userId", Long.class);
            } catch (Exception e) {
                // Token解析失败
            }
        }
        return null;
    }
    
    @Data
    static class BlogOwnerInfo {
        private String nickname;
        private String avatarUrl;
        private String email;
        private String introduction;
        private String githubUrl;
        private String location;
    }
}

