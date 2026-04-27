package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.GrowthRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 生长发育记录表 Mapper 接口
 */
@Mapper
public interface GrowthRecordMapper extends BaseMapper<GrowthRecord> {

}