package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.TreatmentDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 治疗方案详情表 Mapper 接口
 */
@Mapper
public interface TreatmentDetailMapper extends BaseMapper<TreatmentDetail> {
}