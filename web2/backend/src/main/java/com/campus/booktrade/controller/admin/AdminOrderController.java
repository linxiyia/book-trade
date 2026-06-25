package com.campus.booktrade.controller.admin;

import com.campus.booktrade.common.Result;
import com.campus.booktrade.service.OrderService;
import com.campus.booktrade.vo.OrderVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public Result<PageResult<OrderVO>> list(@RequestParam(required = false) Integer status,
                                              @RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(orderService.adminList(status, page, size));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        orderService.adminDelete(id);
        return Result.ok();
    }
}
