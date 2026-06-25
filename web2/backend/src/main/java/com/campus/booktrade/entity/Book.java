package com.campus.booktrade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("books")
public class Book {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Long categoryId;
    private String coverImage;
    private String description;
    private BigDecimal originalPrice;
    private BigDecimal sellingPrice;
    private Integer status;      // 0=unpublished, 1=published, 2=sold
    private Long sellerId;
    private String location;
    private Integer viewCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
