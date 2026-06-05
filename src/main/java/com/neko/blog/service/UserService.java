package com.neko.blog.service;

import com.neko.blog.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {
    User findByUsername(String username);
    User register(String email, String password, String nickname);
    String login(String username, String password);
    void changePassword(Long userId, String oldPassword, String newPassword);
}
