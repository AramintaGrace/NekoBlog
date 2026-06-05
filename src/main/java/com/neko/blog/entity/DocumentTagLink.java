package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("document_tag_link")
public class DocumentTagLink {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long documentId;
    private Long tagId;
    private LocalDateTime createdAt;
}
