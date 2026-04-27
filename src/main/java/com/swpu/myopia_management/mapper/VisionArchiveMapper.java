package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.VisionArchive;
import org.apache.ibatis.annotations.Mapper;

/**
 * 视力档案主表 Mapper 接口
 */
@Mapper
public interface VisionArchiveMapper extends BaseMapper<VisionArchive> {

}