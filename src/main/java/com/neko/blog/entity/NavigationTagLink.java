package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("navigation_tag_link")
public class NavigationTagLink {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long navigationId;
    private Long tagId;
    private LocalDateTime createdAt;
}
