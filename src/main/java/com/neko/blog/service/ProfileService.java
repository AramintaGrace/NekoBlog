package com.neko.blog.service;

import com.neko.blog.entity.Profile;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ProfileService extends IService<Profile> {
    Profile getProfileByUserId(Long userId);
    Profile saveOrUpdateProfile(Long userId, Profile profile);
}

