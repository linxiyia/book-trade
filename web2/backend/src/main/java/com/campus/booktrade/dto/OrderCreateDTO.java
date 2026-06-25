package com.campus.booktrade.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderCreateDTO {
    @NotNull(message = "书籍ID不能为空")
    private Long bookId;
    private String remark;
    private Long addressId;
}
