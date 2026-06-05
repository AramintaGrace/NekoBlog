package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("project_tag_link")
public class ProjectTagLink {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long tagId;
    private LocalDateTime createdAt;
}
