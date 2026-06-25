package com.campus.booktrade.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class StatsVO {
    private String name;        // month or categoryName
    private BigDecimal value;   // amount
    private Long count;         // order count or book count
}
