package com.campus.booktrade.controller.admin;

import com.campus.booktrade.common.Result;
import com.campus.booktrade.dto.BookQueryDTO;
import com.campus.booktrade.dto.StatusDTO;
import com.campus.booktrade.service.BookService;
import com.campus.booktrade.vo.BookCardVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/books")
public class AdminBookController {

    @Autowired
    private BookService bookService;

    @GetMapping
    public Result<PageResult<BookCardVO>> list(BookQueryDTO query) {
        return Result.ok(bookService.adminList(query));
    }

    @PutMapping("/{id}/status")
    public Result<?> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
        bookService.adminChangeStatus(id, dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        bookService.adminDelete(id);
        return Result.ok();
    }
}
