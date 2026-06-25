package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.dto.OrderCreateDTO;
import com.campus.booktrade.service.OrderService;
import com.campus.booktrade.vo.OrderVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Result<?> create(@CurrentUser Long userId, @Valid @RequestBody OrderCreateDTO dto) {
        orderService.create(userId, dto);
        return Result.ok("下单成功");
    }

    @GetMapping
    public Result<PageResult<OrderVO>> myOrders(@CurrentUser Long userId,
                                                  @RequestParam(defaultValue = "buyer") String role,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(orderService.myOrders(userId, role, status, page, size));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(@CurrentUser Long userId, @PathVariable Long id) {
        return Result.ok(orderService.detail(userId, id));
    }

    @PutMapping("/{id}/confirm")
    public Result<?> confirm(@CurrentUser Long userId, @PathVariable Long id) {
        orderService.confirm(userId, id);
        return Result.ok("确认成功");
    }

    @PutMapping("/{id}/complete")
    public Result<?> complete(@CurrentUser Long userId, @PathVariable Long id) {
        orderService.complete(userId, id);
        return Result.ok("交易完成");
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@CurrentUser Long userId, @PathVariable Long id) {
        orderService.cancel(userId, id);
        return Result.ok("取消成功");
    }
}
