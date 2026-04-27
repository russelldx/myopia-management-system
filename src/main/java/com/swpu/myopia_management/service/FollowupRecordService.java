package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.FollowupRecord;
import com.swpu.myopia_management.model.dto.FollowupRecordCreateDTO;


/**
 * 复诊记录服务接口
 */
public interface FollowupRecordService extends IService<FollowupRecord> {

    /**
     * 创建复诊记录
     *
     * @param createDTO 创建DTO
     * @return 创建的复诊记录ID
     */
    String createFollowupRecord(FollowupRecordCreateDTO createDTO);
}