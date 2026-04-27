package com.swpu.myopia_management.service;

import com.swpu.myopia_management.model.dto.PatientResearchGroupDTO;
import com.swpu.myopia_management.model.vo.PatientResearchGroupsVO;

import java.util.List;

/**
 * 患者研究分组服务接口
 */
public interface PatientResearchGroupService {
    
    /**
     * 更新患者的研究分组
     * @param dto 患者研究分组修改请求
     */
    void updatePatientResearchGroups(PatientResearchGroupDTO dto);
    
    /**
     * 查询患者的研究分组
     * @param patientId 患者ID
     * @return 患者研究分组信息
     */
    PatientResearchGroupsVO getPatientResearchGroups(String patientId);
    
    /**
     * 根据研究分组ID查询患者ID列表
     * @param researchGroupId 研究分组ID
     * @return 患者ID列表
     */
    List<String> getPatientIdsByResearchGroupId(String researchGroupId);
    
    /**
     * 批量查询患者的研究分组ID列表
     * @param patientIds 患者ID列表
     * @return Map<患者ID, 研究分组ID列表>
     */
    java.util.Map<String, List<String>> batchGetResearchGroupIds(List<String> patientIds);
}
