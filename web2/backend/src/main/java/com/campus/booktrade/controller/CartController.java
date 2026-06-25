package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.service.CartService;
import com.campus.booktrade.vo.CartItemVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public Result<PageResult<CartItemVO>> list(@CurrentUser Long userId,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "999") Integer size) {
        return Result.ok(cartService.list(userId, page, size));
    }

    @PostMapping
    public Result<?> add(@CurrentUser Long userId, @RequestBody Map<String, Long> body) {
        cartService.add(userId, body.get("bookId"));
        return Result.ok("已加入购物车");
    }

    @DeleteMapping("/{id}")
    public Result<?> remove(@CurrentUser Long userId, @PathVariable Long id) {
        cartService.remove(userId, id);
        return Result.ok();
    }

    @DeleteMapping
    public Result<?> clear(@CurrentUser Long userId) {
        cartService.clear(userId);
        return Result.ok();
    }
}
