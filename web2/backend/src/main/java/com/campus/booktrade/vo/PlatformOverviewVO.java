package com.campus.booktrade.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PlatformOverviewVO {
    private Long totalUsers;
    private Long totalBooks;
    private Long totalOrders;
    private BigDecimal totalRevenue;
    private Long activeUsersToday;
}
