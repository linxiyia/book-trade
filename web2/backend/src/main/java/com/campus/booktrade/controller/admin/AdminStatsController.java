package com.campus.booktrade.controller.admin;

import com.campus.booktrade.common.Result;
import com.campus.booktrade.service.StatsService;
import com.campus.booktrade.vo.PlatformOverviewVO;
import com.campus.booktrade.vo.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/overview")
    public Result<PlatformOverviewVO> overview() {
        return Result.ok(statsService.adminOverview());
    }

    @GetMapping("/transactions")
    public Result<List<StatsVO>> transactions(@RequestParam(defaultValue = "2026") Integer year) {
        return Result.ok(statsService.adminTransactions(year));
    }

    @GetMapping("/categories")
    public Result<List<StatsVO>> categories() {
        return Result.ok(statsService.adminCategories());
    }

    @GetMapping("/users")
    public Result<List<StatsVO>> usersStats(@RequestParam(defaultValue = "2026") Integer year) {
        return Result.ok(statsService.adminUsersStats(year));
    }
}
