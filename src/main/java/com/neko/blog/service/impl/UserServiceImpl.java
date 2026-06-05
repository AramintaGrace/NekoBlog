package com.neko.blog.service.impl;

import com.neko.blog.config.JwtConfig;
import com.neko.blog.entity.User;
import com.neko.blog.mapper.UserMapper;
import com.neko.blog.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtConfig jwtConfig;

    @Override
    public User findByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    @Override
    public User register(String email, String password, String nickname) {
        // 验证邮箱
        if (email == null || email.trim().isEmpty()) {
            throw new RuntimeException("邮箱不能为空");
        }
        String emailTrimmed = email.trim();
        if (!emailTrimmed.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new RuntimeException("邮箱格式不正确");
        }

        // 验证密码
        if (password == null || password.length() < 8) {
            throw new RuntimeException("密码长度至少8位");
        }
        if (password.length() > 50) {
            throw new RuntimeException("密码长度不能超过50位");
        }

        // 验证昵称
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new RuntimeException("昵称不能为空");
        }
        if (nickname.length() > 50) {
            throw new RuntimeException("昵称长度不能超过50");
        }

        if (findByUsername(emailTrimmed) != null) {
            throw new RuntimeException("该邮箱已被注册");
        }

        User user = new User();
        user.setUsername(emailTrimmed);  // email is stored as username
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname.trim());
        user.setRole("USER");
        user.setStatus(1);
        save(user);
        return user;
    }

    @Override
    public String login(String username, String password) {
        User user = findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("邮箱或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        return jwtConfig.generateToken(user.getId(), user.getUsername(), user.getRole());
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new RuntimeException("原密码不能为空");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        // 验证新密码
        if (newPassword == null || newPassword.length() < 8) {
            throw new RuntimeException("新密码长度至少8位");
        }
        if (newPassword.length() > 50) {
            throw new RuntimeException("新密码长度不能超过50位");
        }

        // 新密码不能与旧密码相同
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new RuntimeException("新密码不能与旧密码相同");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }
}
