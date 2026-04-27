package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.Student;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生基本信息表 Mapper 接口
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {

}