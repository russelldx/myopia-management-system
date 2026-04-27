package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.PatientResearchGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 患者-研究分组关联表 Mapper 接口
 */
@Mapper
public interface PatientResearchGroupMapper extends BaseMapper<PatientResearchGroup> {
    
    /**
     * 根据患者ID查询研究分组ID列表
     * @param patientId 患者ID
     * @return 研究分组ID列表
     */
    List<String> selectResearchGroupIdsByPatientId(@Param("patientId") String patientId);
    
    /**
     * 根据研究分组ID查询患者ID列表
     * @param researchGroupId 研究分组ID
     * @return 患者ID列表
     */
    List<String> selectPatientIdsByResearchGroupId(@Param("researchGroupId") String researchGroupId);

    /**
     * 查询所有已分组的患者ID列表（去重）
     * @return 患者ID列表
     */
    List<String> selectAllGroupedPatientIds();
}
