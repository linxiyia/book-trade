package com.campus.booktrade.service;

import com.campus.booktrade.dto.OrderCreateDTO;
import com.campus.booktrade.vo.OrderVO;
import com.campus.booktrade.vo.PageResult;

public interface OrderService {
    void create(Long buyerId, OrderCreateDTO dto);
    PageResult<OrderVO> myOrders(Long userId, String role, Integer status, Integer page, Integer size);
    OrderVO detail(Long userId, Long orderId);
    void confirm(Long userId, Long orderId);
    void complete(Long userId, Long orderId);
    void cancel(Long userId, Long orderId);

    // Admin
    PageResult<OrderVO> adminList(Integer status, Integer page, Integer size);
    void adminDelete(Long orderId);
}
