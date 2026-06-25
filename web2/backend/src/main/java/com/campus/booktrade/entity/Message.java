package com.campus.booktrade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("messages")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type;        // 0=system, 1=order
    private Long relatedId;
    private Integer isRead;      // 0=unread, 1=read
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
