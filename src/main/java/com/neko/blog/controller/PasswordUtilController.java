package com.neko.blog.controller;

import com.neko.blog.common.Result;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 密码工具Controller
 * 用于生成BCrypt密码哈希
 * 注意：生产环境应该删除此Controller
 */
@RestController
@RequestMapping("/api/util")
public class PasswordUtilController {
    
    @GetMapping("/generate-password")
    public Result<Map<String, String>> generatePassword(@RequestParam String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode(password);
        
        Map<String, String> result = new HashMap<>();
        result.put("originalPassword", password);
        result.put("hashedPassword", hashedPassword);
        result.put("sql", String.format(
            "UPDATE user SET password = '%s' WHERE username = 'araminta_grace@outlook.com';",
            hashedPassword
        ));
        
        return Result.success(result);
    }
    
    @GetMapping("/verify-password")
    public Result<Boolean> verifyPassword(
            @RequestParam String password,
            @RequestParam String hashedPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        boolean matches = encoder.matches(password, hashedPassword);
        return Result.success(matches);
    }
}

