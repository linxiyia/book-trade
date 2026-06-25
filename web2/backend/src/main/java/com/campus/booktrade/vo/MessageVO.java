package com.campus.booktrade.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MessageVO {
    private Long id;
    private String title;
    private String content;
    private Integer type;
    private Long relatedId;
    private Integer isRead;
    private LocalDateTime createTime;
}
