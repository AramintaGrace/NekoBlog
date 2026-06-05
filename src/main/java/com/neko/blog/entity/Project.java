package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("project")
public class Project {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String htmlContent;
    private String coverUrl;
    private String markdownUrl;
    private Long authorId;
    private String category;
    private Integer status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer isTop;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
