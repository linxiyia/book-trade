package com.campus.booktrade.dto;

import lombok.Data;

@Data
public class BookQueryDTO {
    private Integer page = 1;
    private Integer size = 20;
    private Long categoryId;
    private String keyword;
    private String sort = "create_time";
}
