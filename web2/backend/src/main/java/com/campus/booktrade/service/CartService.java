package com.campus.booktrade.service;

import com.campus.booktrade.vo.CartItemVO;
import com.campus.booktrade.vo.PageResult;

public interface CartService {
    PageResult<CartItemVO> list(Long userId, Integer page, Integer size);
    void add(Long userId, Long bookId);
    void remove(Long userId, Long cartItemId);
    void clear(Long userId);
}
