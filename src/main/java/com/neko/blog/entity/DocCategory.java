package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("doc_category")
public class DocCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String code;
    private String description;
    private Integer sortOrder;
    private Long parentId;
    private Integer docCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

