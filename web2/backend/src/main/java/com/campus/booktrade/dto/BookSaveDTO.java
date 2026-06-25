package com.campus.booktrade.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class BookSaveDTO {
    @NotBlank(message = "书名不能为空")
    private String title;
    private String author;
    private String isbn;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    private String description;
    private BigDecimal originalPrice;
    @NotNull(message = "售价不能为空")
    private BigDecimal sellingPrice;
    private String location;
}
