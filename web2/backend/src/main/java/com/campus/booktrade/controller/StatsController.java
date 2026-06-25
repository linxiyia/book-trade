package com.campus.booktrade.controller;

import com.campus.booktrade.common.CurrentUser;
import com.campus.booktrade.common.Result;
import com.campus.booktrade.service.StatsService;
import com.campus.booktrade.vo.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats/user")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/transactions")
    public Result<List<StatsVO>> transactions(@CurrentUser Long userId,
                                               @RequestParam(defaultValue = "2026") Integer year) {
        return Result.ok(statsService.userTransactions(userId, year));
    }

    @GetMapping("/categories")
    public Result<List<StatsVO>> categories(@CurrentUser Long userId) {
        return Result.ok(statsService.userCategories(userId));
    }
}
