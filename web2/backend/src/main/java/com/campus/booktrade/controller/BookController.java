package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.dto.BookQueryDTO;
import com.campus.booktrade.dto.BookSaveDTO;
import com.campus.booktrade.dto.StatusDTO;
import com.campus.booktrade.service.BookService;
import com.campus.booktrade.vo.BookCardVO;
import com.campus.booktrade.vo.BookDetailVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping
    public Result<PageResult<BookCardVO>> list(BookQueryDTO query) {
        return Result.ok(bookService.list(query));
    }

    @GetMapping("/{id}")
    public Result<BookDetailVO> detail(@PathVariable Long id) {
        return Result.ok(bookService.detail(id));
    }

    @PostMapping
    public Result<?> create(@CurrentUser Long userId,
                            @Valid BookSaveDTO dto,
                            @RequestParam(value = "cover", required = false) MultipartFile cover) {
        bookService.create(userId, dto, cover);
        return Result.ok("发布成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@CurrentUser Long userId,
                            @PathVariable Long id,
                            @Valid BookSaveDTO dto,
                            @RequestParam(value = "cover", required = false) MultipartFile cover) {
        bookService.update(userId, id, dto, cover);
        return Result.ok("更新成功");
    }

    @PutMapping("/{id}/status")
    public Result<?> changeStatus(@CurrentUser Long userId,
                                   @PathVariable Long id,
                                   @Valid @RequestBody StatusDTO dto) {
        bookService.changeStatus(userId, id, dto);
        return Result.ok("操作成功");
    }

    @GetMapping("/my")
    public Result<PageResult<BookCardVO>> myBooks(@CurrentUser Long userId,
                                                    @RequestParam(required = false) Integer status,
                                                    @RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(bookService.myBooks(userId, status, page, size));
    }
}
