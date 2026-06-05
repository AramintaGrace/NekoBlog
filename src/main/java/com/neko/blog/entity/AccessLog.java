package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("access_log")
public class AccessLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ip;
    private String uri;
    private String method;
    private String userAgent;
    private String referer;
    private Integer responseTime;
    private Long userId;
    private LocalDateTime createdAt;
}
