package com.campus.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.booktrade.common.BizException;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.CartItem;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.mapper.BookMapper;
import com.campus.booktrade.mapper.CartItemMapper;
import com.campus.booktrade.mapper.UserMapper;
import com.campus.booktrade.service.CartService;
import com.campus.booktrade.vo.CartItemVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public PageResult<CartItemVO> list(Long userId, Integer pageNum, Integer size) {
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId)
               .orderByDesc(CartItem::getCreateTime);

        Page<CartItem> page = new Page<>(pageNum, size);
        cartItemMapper.selectPage(page, wrapper);

        List<CartItemVO> records = page.getRecords().stream().map(item -> {
            Book book = bookMapper.selectById(item.getBookId());
            String sellerName = "";
            if (book != null && book.getSellerId() != null) {
                User seller = userMapper.selectById(book.getSellerId());
                if (seller != null) {
                    sellerName = seller.getNickname();
                }
            }
            return CartItemVO.builder()
                    .id(item.getId())
                    .bookId(item.getBookId())
                    .bookTitle(book != null ? book.getTitle() : "书籍已删除")
                    .bookCover(book != null ? book.getCoverImage() : "")
                    .sellingPrice(book != null ? book.getSellingPrice() : null)
                    .sellerName(sellerName)
                    .bookStatus(book != null ? book.getStatus() : null)
                    .createTime(item.getCreateTime())
                    .build();
        }).collect(Collectors.toList());

        return PageResult.of(page, records);
    }

    @Override
    public void add(Long userId, Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException("书籍不存在");
        }
        if (book.getStatus() != 1) {
            throw new BizException("该书籍不在售");
        }
        if (book.getSellerId().equals(userId)) {
            throw new BizException("不能将自己的书籍加入购物车");
        }

        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setBookId(bookId);
        try {
            cartItemMapper.insert(item);
        } catch (DuplicateKeyException e) {
            throw new BizException("该书籍已在购物车中");
        } catch (Exception e) {
            // Check if it's a duplicate by querying
            Long count = cartItemMapper.selectCount(
                    new LambdaQueryWrapper<CartItem>()
                            .eq(CartItem::getUserId, userId)
                            .eq(CartItem::getBookId, bookId));
            if (count > 0) {
                throw new BizException("该书籍已在购物车中");
            }
            throw new BizException("添加购物车失败");
        }
    }

    @Override
    public void remove(Long userId, Long cartItemId) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException("购物车项不存在");
        }
        cartItemMapper.deleteById(cartItemId);
    }

    @Override
    public void clear(Long userId) {
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId);
        cartItemMapper.delete(wrapper);
    }
}
