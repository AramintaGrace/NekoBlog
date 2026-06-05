package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("file_object")
public class FileObject {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String ossBucket;
    private String ossKey;
    private String url;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime createdAt;
}

