package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.PatientResearchGroupDTO;
import com.swpu.myopia_management.model.vo.PatientResearchGroupsVO;
import com.swpu.myopia_management.service.PatientResearchGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者研究分组管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/patient-research-groups")
@Tag(name = "患者研究分组管理", description = "患者研究分组的增删改查接口")
public class PatientResearchGroupController {
    
    private final PatientResearchGroupService patientResearchGroupService;
    
    public PatientResearchGroupController(PatientResearchGroupService patientResearchGroupService) {
        this.patientResearchGroupService = patientResearchGroupService;
    }
    
    /**
     * 更新患者的研究分组
     */
    @PutMapping
    @Operation(summary = "更新患者研究分组", description = "为患者分配或移除研究分组（支持多选）")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Void> updatePatientResearchGroups(@Valid @RequestBody PatientResearchGroupDTO dto) {
        log.info("更新患者研究分组请求，患者ID: {}", dto.getPatientId());
        patientResearchGroupService.updatePatientResearchGroups(dto);
        return Result.success();
    }
    
    /**
     * 查询患者的研究分组
     */
    @GetMapping("/{patientId}")
    @Operation(summary = "查询患者研究分组", description = "获取指定患者的所有研究分组")
    public Result<PatientResearchGroupsVO> getPatientResearchGroups(@PathVariable String patientId) {
        log.info("查询患者研究分组，患者ID: {}", patientId);
        PatientResearchGroupsVO vo = patientResearchGroupService.getPatientResearchGroups(patientId);
        return Result.success(vo);
    }
    
    /**
     * 根据研究分组ID查询患者列表
     */
    @GetMapping("/patients/by-group/{researchGroupId}")
    @Operation(summary = "按研究分组查询患者", description = "获取指定研究分组下的所有患者ID列表")
    public Result<List<String>> getPatientsByResearchGroup(@PathVariable String researchGroupId) {
        log.info("按研究分组查询患者，分组ID: {}", researchGroupId);
        List<String> patientIds = patientResearchGroupService.getPatientIdsByResearchGroupId(researchGroupId);
        return Result.success(patientIds);
    }
}
