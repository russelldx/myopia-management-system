package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.EyeglassPrescription;
import org.apache.ibatis.annotations.Mapper;

/**
 * 配镜处方Mapper接口
 *
 */
@Mapper
public interface EyeglassPrescriptionMapper extends BaseMapper<EyeglassPrescription> {
}