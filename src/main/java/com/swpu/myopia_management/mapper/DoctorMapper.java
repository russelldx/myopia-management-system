package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医生表 Mapper 接口
 */
@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {

}