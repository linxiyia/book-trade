package com.campus.booktrade.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long bookId;
    private String bookTitle;
    private String bookCover;
    private BigDecimal amount;
    private Long buyerId;
    private String buyerName;
    private Long sellerId;
    private String sellerName;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
