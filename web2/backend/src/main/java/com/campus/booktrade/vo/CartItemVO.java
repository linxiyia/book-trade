package com.campus.booktrade.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CartItemVO {
    private Long id;
    private Long bookId;
    private String bookTitle;
    private String bookCover;
    private BigDecimal sellingPrice;
    private String sellerName;
    private Integer bookStatus;
    private LocalDateTime createTime;
}
