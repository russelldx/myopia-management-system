package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表（统一认证） Mapper 接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}