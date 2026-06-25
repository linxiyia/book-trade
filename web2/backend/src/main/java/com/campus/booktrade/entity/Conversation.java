package com.campus.booktrade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("conversations")
public class Conversation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long user1Id;
    private Long user2Id;
    private Long bookId;
    private String lastMessage;
    private LocalDateTime lastTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
