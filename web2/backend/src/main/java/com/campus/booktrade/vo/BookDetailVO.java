package com.campus.booktrade.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BookDetailVO {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String coverImage;
    private String description;
    private BigDecimal sellingPrice;
    private BigDecimal originalPrice;
    private Long categoryId;
    private String categoryName;
    private Long sellerId;
    private String sellerName;
    private String sellerAvatar;
    private String location;
    private Integer status;
    private Integer viewCount;
    private LocalDateTime createTime;
}
