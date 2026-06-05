package com.neko.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("featured")
public class Featured {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long itemId;
    private String itemType;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
