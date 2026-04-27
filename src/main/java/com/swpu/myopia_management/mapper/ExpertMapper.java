package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.Expert;
import org.apache.ibatis.annotations.Mapper;

/**
 * 专家风采 Mapper 接口
 */
@Mapper
public interface ExpertMapper extends BaseMapper<Expert> {
}
