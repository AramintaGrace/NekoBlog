package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("profile")
public class Profile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String introduction;
    private String avatarUrl;
    private String githubUrl;
    private String email;
    private String location;
    private String aboutContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

