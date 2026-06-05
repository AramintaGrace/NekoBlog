package com.neko.blog.service.impl;

import com.neko.blog.entity.Profile;
import com.neko.blog.mapper.ProfileMapper;
import com.neko.blog.service.ProfileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ProfileServiceImpl extends ServiceImpl<ProfileMapper, Profile> implements ProfileService {
    
    @Override
    public Profile getProfileByUserId(Long userId) {
        Profile profile = getOne(new LambdaQueryWrapper<Profile>().eq(Profile::getUserId, userId));
        if (profile == null) {
            // 如果不存在，创建一个新的
            profile = new Profile();
            profile.setUserId(userId);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            save(profile);
        }
        return profile;
    }
    
    @Override
    public Profile saveOrUpdateProfile(Long userId, Profile profile) {
        Profile existing = getOne(new LambdaQueryWrapper<Profile>().eq(Profile::getUserId, userId));
        
        if (existing != null) {
            // 更新现有记录
            profile.setId(existing.getId());
            profile.setUserId(userId);
            profile.setUpdatedAt(LocalDateTime.now());
            updateById(profile);
            return profile;
        } else {
            // 创建新记录
            profile.setUserId(userId);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            save(profile);
            return profile;
        }
    }
}

