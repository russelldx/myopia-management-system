package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.VisionExamination;
import com.swpu.myopia_management.model.dto.VisionExaminationCreateDTO;

/**
 * 视力检查记录服务接口
 *

 */
public interface VisionExaminationService extends IService<VisionExamination> {

    /**
     * 创建视力检查记录
     *
     * @param createDTO 创建DTO
     * @return 创建的视力检查记录ID
     */
    String createVisionExamination(VisionExaminationCreateDTO createDTO);
}