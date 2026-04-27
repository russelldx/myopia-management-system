package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.FollowupRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 复诊记录表 Mapper 接口
 */
@Mapper
public interface FollowupRecordMapper extends BaseMapper<FollowupRecord> {

}