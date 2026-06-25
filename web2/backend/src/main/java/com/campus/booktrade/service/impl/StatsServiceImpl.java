package com.campus.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.Order;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.mapper.BookMapper;
import com.campus.booktrade.mapper.CategoryMapper;
import com.campus.booktrade.mapper.OrderMapper;
import com.campus.booktrade.mapper.UserMapper;
import com.campus.booktrade.service.StatsService;
import com.campus.booktrade.vo.PlatformOverviewVO;
import com.campus.booktrade.vo.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<StatsVO> userTransactions(Long userId, Integer year) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId))
               .in(Order::getStatus, Arrays.asList(1, 2)) // confirmed & completed
               .apply("YEAR(create_time) = {0}", year);
        List<Order> orders = orderMapper.selectList(wrapper);

        // Group by month manually
        Map<Integer, BigDecimal> monthlyAmounts = new LinkedHashMap<>();
        Map<Integer, Long> monthlyCounts = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) {
            monthlyAmounts.put(i, BigDecimal.ZERO);
            monthlyCounts.put(i, 0L);
        }
        for (Order order : orders) {
            int month = order.getCreateTime().getMonthValue();
            BigDecimal currentAmount = monthlyAmounts.get(month);
            BigDecimal addAmount = order.getAmount() != null ? order.getAmount() : BigDecimal.ZERO;
            monthlyAmounts.put(month, currentAmount.add(addAmount));
            monthlyCounts.put(month, monthlyCounts.get(month) + 1L);
        }

        List<StatsVO> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            result.add(StatsVO.builder()
                    .name(i + "月")
                    .value(monthlyAmounts.get(i))
                    .count(monthlyCounts.get(i))
                    .build());
        }
        return result;
    }

    @Override
    public List<StatsVO> userCategories(Long userId) {
        // Get all confirmed & completed orders involving this user (as buyer or seller)
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId))
                     .in(Order::getStatus, Arrays.asList(1, 2));
        List<Order> orders = orderMapper.selectList(orderWrapper);

        // Get book IDs from orders
        Set<Long> bookIds = orders.stream()
                .map(Order::getBookId)
                .collect(Collectors.toSet());

        if (bookIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Get books and group by category
        List<Book> books = bookMapper.selectBatchIds(bookIds);
        Map<Long, Long> categoryCount = new HashMap<>();
        for (Book book : books) {
            if (book.getCategoryId() != null) {
                categoryCount.put(book.getCategoryId(), categoryCount.getOrDefault(book.getCategoryId(), 0L) + 1L);
            }
        }

        // Get category names
        return categoryCount.entrySet().stream().map(entry -> {
            String categoryName = "未知分类";
            if (entry.getKey() != null) {
                com.campus.booktrade.entity.Category cat = categoryMapper.selectById(entry.getKey());
                if (cat != null) {
                    categoryName = cat.getName();
                }
            }
            return StatsVO.builder()
                    .name(categoryName)
                    .value(BigDecimal.ZERO)
                    .count(entry.getValue())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public PlatformOverviewVO adminOverview() {
        long totalUsers = userMapper.selectCount(null);
        long totalBooks = bookMapper.selectCount(null);
        long totalOrders = orderMapper.selectCount(null);

        // Total revenue from confirmed & completed orders
        List<Order> completedOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().in(Order::getStatus, Arrays.asList(1, 2)));
        BigDecimal totalRevenue = completedOrders.stream()
                .map(order -> order.getAmount() != null ? order.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Active users today (users registered or updated today)
        long activeToday = userMapper.selectCount(
                new LambdaQueryWrapper<User>().apply("DATE(create_time) = CURDATE()"));

        return PlatformOverviewVO.builder()
                .totalUsers(totalUsers)
                .totalBooks(totalBooks)
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue)
                .activeUsersToday(activeToday)
                .build();
    }

    @Override
    public List<StatsVO> adminTransactions(Integer year) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Order::getStatus, Arrays.asList(1, 2)) // confirmed & completed
               .apply("YEAR(create_time) = {0}", year);
        List<Order> orders = orderMapper.selectList(wrapper);

        Map<Integer, BigDecimal> monthlyAmounts = new LinkedHashMap<>();
        Map<Integer, Long> monthlyCounts = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) {
            monthlyAmounts.put(i, BigDecimal.ZERO);
            monthlyCounts.put(i, 0L);
        }
        for (Order order : orders) {
            int month = order.getCreateTime().getMonthValue();
            BigDecimal currentAmount = monthlyAmounts.get(month);
            BigDecimal addAmount = order.getAmount() != null ? order.getAmount() : BigDecimal.ZERO;
            monthlyAmounts.put(month, currentAmount.add(addAmount));
            monthlyCounts.put(month, monthlyCounts.get(month) + 1L);
        }

        List<StatsVO> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            result.add(StatsVO.builder()
                    .name(i + "月")
                    .value(monthlyAmounts.get(i))
                    .count(monthlyCounts.get(i))
                    .build());
        }
        return result;
    }

    @Override
    public List<StatsVO> adminCategories() {
        // Get all distinct books that have been ordered
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Order::getBookId).groupBy(Order::getBookId);
        List<Order> distinctOrders = orderMapper.selectList(wrapper);

        Set<Long> bookIds = distinctOrders.stream()
                .map(Order::getBookId)
                .collect(Collectors.toSet());

        if (bookIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Book> books = bookMapper.selectBatchIds(bookIds);
        Map<Long, Long> categoryCount = new HashMap<>();
        for (Book book : books) {
            if (book.getCategoryId() != null) {
                categoryCount.put(book.getCategoryId(), categoryCount.getOrDefault(book.getCategoryId(), 0L) + 1L);
            }
        }

        return categoryCount.entrySet().stream().map(entry -> {
            String categoryName = "未知分类";
            if (entry.getKey() != null) {
                com.campus.booktrade.entity.Category cat = categoryMapper.selectById(entry.getKey());
                if (cat != null) {
                    categoryName = cat.getName();
                }
            }
            return StatsVO.builder()
                    .name(categoryName)
                    .value(BigDecimal.ZERO)
                    .count(entry.getValue())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<StatsVO> adminUsersStats(Integer year) {
        // Monthly new user registrations
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("YEAR(create_time) = {0}", year);
        List<User> users = userMapper.selectList(wrapper);

        Map<Integer, Long> monthlyCounts = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) {
            monthlyCounts.put(i, 0L);
        }
        for (User user : users) {
            int month = user.getCreateTime().getMonthValue();
            monthlyCounts.put(month, monthlyCounts.get(month) + 1L);
        }

        List<StatsVO> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            result.add(StatsVO.builder()
                    .name(i + "月")
                    .value(BigDecimal.ZERO)
                    .count(monthlyCounts.get(i))
                    .build());
        }
        return result;
    }
}
