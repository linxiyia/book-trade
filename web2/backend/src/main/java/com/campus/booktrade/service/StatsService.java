package com.campus.booktrade.service;

import com.campus.booktrade.vo.PlatformOverviewVO;
import com.campus.booktrade.vo.StatsVO;
import java.util.List;

public interface StatsService {
    List<StatsVO> userTransactions(Long userId, Integer year);
    List<StatsVO> userCategories(Long userId);
    PlatformOverviewVO adminOverview();
    List<StatsVO> adminTransactions(Integer year);
    List<StatsVO> adminCategories();
    List<StatsVO> adminUsersStats(Integer year);
}
