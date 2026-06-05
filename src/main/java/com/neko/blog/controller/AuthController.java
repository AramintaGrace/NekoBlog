package com.neko.blog.controller;

import com.neko.blog.common.Result;
import com.neko.blog.config.JwtConfig;
import com.neko.blog.entity.User;
import com.neko.blog.service.UserService;
import com.neko.blog.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtConfig jwtConfig;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.register(
                request.getEmail(),
                request.getPassword(),
                request.getNickname()
            );
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            String token = userService.login(request.getEmail(), request.getPassword());
            User user = userService.findByUsername(request.getEmail());
            user.setPassword(null);
            return Result.success(new LoginResponse(token, user));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "修改密码")
    @PostMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request, HttpServletRequest httpRequest) {
        try {
            Long userId = getUserId(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
            userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private Long getUserId(HttpServletRequest request) {
        try {
            String token = JwtUtil.getTokenFromRequest(request);
            if (token != null && !jwtConfig.isTokenExpired(token)) {
                Claims claims = jwtConfig.parseToken(token);
                return claims.get("userId", Long.class);
            }
        } catch (Exception e) {
            // Token解析失败
        }
        return null;
    }

    @Data
    static class RegisterRequest {
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        private String email;

        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 50, message = "密码长度必须在8-50之间")
        private String password;

        @NotBlank(message = "昵称不能为空")
        @Size(min = 1, max = 50, message = "昵称长度必须在1-50之间")
        private String nickname;
    }

    @Data
    static class LoginRequest {
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        private String email;

        @NotBlank(message = "密码不能为空")
        private String password;
    }

    @Data
    static class LoginResponse {
        private String token;
        private User user;

        public LoginResponse(String token, User user) {
            this.token = token;
            this.user = user;
        }
    }

    @Data
    static class ChangePasswordRequest {
        @NotBlank(message = "原密码不能为空")
        private String oldPassword;

        @NotBlank(message = "新密码不能为空")
        @Size(min = 8, max = 50, message = "新密码长度必须在8-50之间")
        private String newPassword;
    }
}
