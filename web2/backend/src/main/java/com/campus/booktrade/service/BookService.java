package com.campus.booktrade.service;

import com.campus.booktrade.dto.*;
import com.campus.booktrade.vo.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.multipart.MultipartFile;

public interface BookService {
    PageResult<BookCardVO> list(BookQueryDTO query);
    BookDetailVO detail(Long id);
    void create(Long userId, BookSaveDTO dto, MultipartFile cover);
    void update(Long userId, Long bookId, BookSaveDTO dto, MultipartFile cover);
    void changeStatus(Long userId, Long bookId, StatusDTO dto);
    PageResult<BookCardVO> myBooks(Long userId, Integer status, Integer page, Integer size);

    // Admin
    PageResult<BookCardVO> adminList(BookQueryDTO query);
    void adminChangeStatus(Long bookId, StatusDTO dto);
    void adminDelete(Long bookId);
}
