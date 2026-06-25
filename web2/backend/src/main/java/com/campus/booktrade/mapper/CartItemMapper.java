package com.campus.booktrade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.booktrade.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
}
