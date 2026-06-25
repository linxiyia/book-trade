package com.campus.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.booktrade.common.BizException;
import com.campus.booktrade.dto.OrderCreateDTO;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.Message;
import com.campus.booktrade.entity.Order;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.mapper.BookMapper;
import com.campus.booktrade.mapper.MessageMapper;
import com.campus.booktrade.mapper.OrderMapper;
import com.campus.booktrade.mapper.UserMapper;
import com.campus.booktrade.service.OrderService;
import com.campus.booktrade.vo.OrderVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Override
    @Transactional
    public void create(Long buyerId, OrderCreateDTO dto) {
        Book book = bookMapper.selectById(dto.getBookId());
        if (book == null) {
            throw new BizException("书籍不存在");
        }
        if (book.getStatus() != 1) {
            throw new BizException("该书籍已被购买或已下架");
        }
        if (book.getSellerId().equals(buyerId)) {
            throw new BizException("不能购买自己的书籍");
        }

        // Generate order number
        String orderNo = UUID.randomUUID().toString().replace("-", "").substring(0, 32);

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setBookId(book.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(book.getSellerId());
        order.setAmount(book.getSellingPrice());
        order.setStatus(0); // pending
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        // Update book status to sold
        book.setStatus(2);
        bookMapper.updateById(book);

        // Send message to seller
        User buyer = userMapper.selectById(buyerId);
        String buyerName = buyer != null ? buyer.getNickname() : "用户";
        Message msg = new Message();
        msg.setUserId(book.getSellerId());
        msg.setTitle("新订单通知");
        msg.setContent(buyerName + " 购买了您的书籍《" + book.getTitle() + "》，请及时处理");
        msg.setType(1);
        msg.setRelatedId(order.getId());
        msg.setIsRead(0);
        messageMapper.insert(msg);
    }

    @Override
    public PageResult<OrderVO> myOrders(Long userId, String role, Integer status, Integer pageNum, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if ("buyer".equals(role)) {
            wrapper.eq(Order::getBuyerId, userId);
        } else if ("seller".equals(role)) {
            wrapper.eq(Order::getSellerId, userId);
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = new Page<>(pageNum, size);
        orderMapper.selectPage(page, wrapper);

        List<OrderVO> records = page.getRecords().stream().map(order -> {
            Book book = bookMapper.selectById(order.getBookId());
            User buyer = userMapper.selectById(order.getBuyerId());
            User seller = userMapper.selectById(order.getSellerId());

            return OrderVO.builder()
                    .id(order.getId())
                    .orderNo(order.getOrderNo())
                    .bookId(order.getBookId())
                    .bookTitle(book != null ? book.getTitle() : "")
                    .bookCover(book != null ? book.getCoverImage() : "")
                    .amount(order.getAmount())
                    .buyerId(order.getBuyerId())
                    .buyerName(buyer != null ? buyer.getNickname() : "")
                    .sellerId(order.getSellerId())
                    .sellerName(seller != null ? seller.getNickname() : "")
                    .status(order.getStatus())
                    .remark(order.getRemark())
                    .createTime(order.getCreateTime())
                    .updateTime(order.getUpdateTime())
                    .build();
        }).collect(Collectors.toList());

        return PageResult.of(page, records);
    }

    @Override
    public OrderVO detail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BizException("无权查看该订单");
        }

        Book book = bookMapper.selectById(order.getBookId());
        User buyer = userMapper.selectById(order.getBuyerId());
        User seller = userMapper.selectById(order.getSellerId());

        return OrderVO.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .bookId(order.getBookId())
                .bookTitle(book != null ? book.getTitle() : "")
                .bookCover(book != null ? book.getCoverImage() : "")
                .amount(order.getAmount())
                .buyerId(order.getBuyerId())
                .buyerName(buyer != null ? buyer.getNickname() : "")
                .sellerId(order.getSellerId())
                .sellerName(seller != null ? seller.getNickname() : "")
                .status(order.getStatus())
                .remark(order.getRemark())
                .createTime(order.getCreateTime())
                .updateTime(order.getUpdateTime())
                .build();
    }

    @Override
    @Transactional
    public void confirm(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!order.getSellerId().equals(userId)) {
            throw new BizException("只有卖家可以确认订单");
        }
        if (order.getStatus() != 0) {
            throw new BizException("当前订单状态不允许确认");
        }
        order.setStatus(1); // confirmed
        orderMapper.updateById(order);

        // Send message to buyer
        Book book = bookMapper.selectById(order.getBookId());
        String bookTitle = book != null ? book.getTitle() : "未知书籍";
        Message msg = new Message();
        msg.setUserId(order.getBuyerId());
        msg.setTitle("订单已确认");
        msg.setContent("卖家已确认您的订单，书籍《" + bookTitle + "》即将发货");
        msg.setType(1);
        msg.setRelatedId(orderId);
        msg.setIsRead(0);
        messageMapper.insert(msg);
    }

    @Override
    @Transactional
    public void complete(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BizException("无权操作该订单");
        }
        if (order.getStatus() != 1) {
            throw new BizException("当前订单状态不允许完成");
        }
        order.setStatus(2); // completed
        orderMapper.updateById(order);

        // Send message to the other party
        boolean isBuyer = order.getBuyerId().equals(userId);
        Long targetUserId = isBuyer ? order.getSellerId() : order.getBuyerId();
        Book book = bookMapper.selectById(order.getBookId());
        String bookTitle = book != null ? book.getTitle() : "未知书籍";

        Message msg = new Message();
        msg.setUserId(targetUserId);
        msg.setTitle("交易完成");
        msg.setContent("书籍《" + bookTitle + "》的交易已完成");
        msg.setType(1);
        msg.setRelatedId(orderId);
        msg.setIsRead(0);
        messageMapper.insert(msg);
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BizException("无权操作该订单");
        }
        if (order.getStatus() == 2) {
            throw new BizException("已完成的订单不能取消");
        }
        if (order.getStatus() == 3) {
            throw new BizException("订单已取消");
        }

        order.setStatus(3); // cancelled
        orderMapper.updateById(order);

        // Restore book status to published
        Book book = bookMapper.selectById(order.getBookId());
        if (book != null && book.getStatus() == 2) {
            book.setStatus(1);
            bookMapper.updateById(book);
        }

        // Send message to the other party
        boolean isBuyer = order.getBuyerId().equals(userId);
        Long targetUserId = isBuyer ? order.getSellerId() : order.getBuyerId();
        String bookTitle = book != null ? book.getTitle() : "未知书籍";
        String canceler = isBuyer ? "买家" : "卖家";

        Message msg = new Message();
        msg.setUserId(targetUserId);
        msg.setTitle("订单已取消");
        msg.setContent(canceler + "已取消书籍《" + bookTitle + "》的订单");
        msg.setType(1);
        msg.setRelatedId(orderId);
        msg.setIsRead(0);
        messageMapper.insert(msg);
    }

    // ==================== Admin Methods ====================

    @Override
    public PageResult<OrderVO> adminList(Integer status, Integer pageNum, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = new Page<>(pageNum, size);
        orderMapper.selectPage(page, wrapper);

        List<OrderVO> records = page.getRecords().stream().map(order -> {
            Book book = bookMapper.selectById(order.getBookId());
            User buyer = userMapper.selectById(order.getBuyerId());
            User seller = userMapper.selectById(order.getSellerId());

            return OrderVO.builder()
                    .id(order.getId())
                    .orderNo(order.getOrderNo())
                    .bookId(order.getBookId())
                    .bookTitle(book != null ? book.getTitle() : "")
                    .bookCover(book != null ? book.getCoverImage() : "")
                    .amount(order.getAmount())
                    .buyerId(order.getBuyerId())
                    .buyerName(buyer != null ? buyer.getNickname() : "")
                    .sellerId(order.getSellerId())
                    .sellerName(seller != null ? seller.getNickname() : "")
                    .status(order.getStatus())
                    .remark(order.getRemark())
                    .createTime(order.getCreateTime())
                    .updateTime(order.getUpdateTime())
                    .build();
        }).collect(Collectors.toList());

        return PageResult.of(page, records);
    }

    @Override
    @Transactional
    public void adminDelete(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        orderMapper.deleteById(orderId);

        // Send message to both buyer and seller
        Book book = bookMapper.selectById(order.getBookId());
        String bookTitle = book != null ? book.getTitle() : "未知书籍";

        if (order.getBuyerId() != null) {
            Message msg1 = new Message();
            msg1.setUserId(order.getBuyerId());
            msg1.setTitle("订单删除通知");
            msg1.setContent("您的订单（涉及书籍《" + bookTitle + "》）已被管理员删除");
            msg1.setType(0);
            msg1.setRelatedId(orderId);
            msg1.setIsRead(0);
            messageMapper.insert(msg1);
        }

        if (order.getSellerId() != null && !order.getSellerId().equals(order.getBuyerId())) {
            Message msg2 = new Message();
            msg2.setUserId(order.getSellerId());
            msg2.setTitle("订单删除通知");
            msg2.setContent("您的订单（涉及书籍《" + bookTitle + "》）已被管理员删除");
            msg2.setType(0);
            msg2.setRelatedId(orderId);
            msg2.setIsRead(0);
            messageMapper.insert(msg2);
        }
    }
}
