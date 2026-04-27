package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.VisionExamination;
import org.apache.ibatis.annotations.Mapper;

/**
 * 视力检查记录表 Mapper 接口
 */
@Mapper
public interface VisionExaminationMapper extends BaseMapper<VisionExamination> {

}