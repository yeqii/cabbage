package com.cabbage.dal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cabbage.dal.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
