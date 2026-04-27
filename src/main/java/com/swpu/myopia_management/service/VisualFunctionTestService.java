package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.VisualFunctionTest;
import com.swpu.myopia_management.model.dto.VisualFunctionTestCreateDTO;

/**
 * 视功能检查服务接口
 *
 */
public interface VisualFunctionTestService extends IService<VisualFunctionTest> {

    /**
     * 创建视功能检查记录
     *
     * @param createDTO 创建DTO
     * @return 创建的视功能检查记录ID
     */
    String createVisualFunctionTest(VisualFunctionTestCreateDTO createDTO);
}