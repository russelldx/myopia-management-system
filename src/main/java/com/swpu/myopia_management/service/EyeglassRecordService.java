package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.EyeglassRecord;
import com.swpu.myopia_management.model.dto.EyeglassRecordDTO;
import com.swpu.myopia_management.model.vo.EyeglassRecordVO;
import com.swpu.myopia_management.model.vo.EyeglassStatisticsVO;

import java.io.OutputStream;
import java.util.List;

/**
 * 配镜记录服务接口
 */
public interface EyeglassRecordService extends IService<EyeglassRecord> {
    
    /**
     * 根据患者ID获取配镜记录列表
     * @param patientId 患者ID
     * @return 配镜记录VO列表
     */
    List<EyeglassRecordVO> getEyeglassRecordsByPatientId(String patientId);
    
    /**
     * 创建配镜记录
     * @param recordDTO 配镜记录DTO
     * @return 配镜记录ID
     */
    String createEyeglassRecord(EyeglassRecordDTO recordDTO);
    
    /**
     * 更新配镜记录
     * @param id 配镜记录ID
     * @param recordDTO 配镜记录DTO
     */
    void updateEyeglassRecord(String id, EyeglassRecordDTO recordDTO);
    
    /**
     * 删除配镜记录
     * @param id 配镜记录ID
     */
    void deleteEyeglassRecord(String id);
    
    /**
     * 获取患者当前佩戴的眼镜信息
     * @param patientId 患者ID
     * @return 当前眼镜信息
     */
    EyeglassRecordVO getCurrentEyeglass(String patientId);
    
    /**
     * 获取配镜统计信息
     * @param patientId 患者ID
     * @return 配镜统计VO
     */
    EyeglassStatisticsVO getEyeglassStatistics(String patientId);
    
    /**
     * 导出配镜记录为 Excel
     * @param records 配镜记录列表
     * @param outputStream 输出流
     */
    void exportEyeglassRecords(List<EyeglassRecordVO> records, OutputStream outputStream);
    
    /**
     * 确认取镜（将患者的 isGlasses 字段设置为 0）
     * @param patientId 患者 ID
     */
    void confirmPickUp(String patientId);
}