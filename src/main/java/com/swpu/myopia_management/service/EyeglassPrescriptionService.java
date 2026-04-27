package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.EyeglassPrescription;
import com.swpu.myopia_management.model.dto.PrescriptionGenerateDTO;

/**
 * 配镜处方服务接口
 */
public interface EyeglassPrescriptionService extends IService<EyeglassPrescription> {
    
    /**
     * 生成配镜处方
     * @param generateDTO 处方生成DTO
     * @return 处方ID
     */
    String generatePrescription(PrescriptionGenerateDTO generateDTO);
    
    /**
     * 根据配镜记录ID获取处方列表
     * @param eyeglassRecordId 配镜记录ID
     * @return 处方列表
     */
    java.util.List<EyeglassPrescription> getByEyeglassRecordId(String eyeglassRecordId);
}