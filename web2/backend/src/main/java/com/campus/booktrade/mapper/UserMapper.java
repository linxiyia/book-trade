package com.campus.booktrade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.booktrade.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
