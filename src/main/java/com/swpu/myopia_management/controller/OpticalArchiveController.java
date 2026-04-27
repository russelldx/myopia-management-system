package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.OpticalArchiveCreateDTO;
import com.swpu.myopia_management.model.dto.OpticalArchiveQueryDTO;
import com.swpu.myopia_management.model.dto.OpticalArchiveUpdateDTO;
import com.swpu.myopia_management.model.dto.FollowupRecordCreateDTO;
import com.swpu.myopia_management.model.dto.VisionExaminationCreateDTO;
import com.swpu.myopia_management.model.dto.VisualFunctionTestCreateDTO;
import com.swpu.myopia_management.model.dto.PatientListQueryDTO;
import com.swpu.myopia_management.model.vo.OpticalArchiveDetailVO;
import com.swpu.myopia_management.service.OpticalArchiveService;
import com.swpu.myopia_management.service.FollowupRecordService;
import com.swpu.myopia_management.service.VisionExaminationService;
import com.swpu.myopia_management.service.VisualFunctionTestService;
import com.swpu.myopia_management.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 视光档案管理控制器
 * 提供医生端视光档案的增删改查功能
 */
@RestController
@RequestMapping("/doctor/optical-archive")
@Slf4j
@Validated
@Tag(name = "医生端视光档案管理", description = "提供视光档案的创建、查询、更新、删除等功能")
public class OpticalArchiveController {

    @Resource
    private OpticalArchiveService opticalArchiveService;

    @Resource
    private FollowupRecordService followupRecordService;

    @Resource
    private VisionExaminationService visionExaminationService;

    @Resource
    private VisualFunctionTestService visualFunctionTestService;

    @Resource
    private PatientService patientService;

    /**
     * 查询视光档案详情
     * 根据患者ID查询完整的视光档案信息
     *
     * @param queryDTO 查询条件
     * @return 视光档案详情
     */
    @PostMapping("/detail")
    @Operation(summary = "查询视光档案详情", description = "根据患者ID查询视光档案的完整信息，包括各类检查记录")
    @SaCheckRole(UserType.DOCTOR)
    public Result<OpticalArchiveDetailVO> getOpticalArchiveDetail(@RequestBody @Valid OpticalArchiveQueryDTO queryDTO) {
        log.info("查询视光档案详情请求: patientId={}", queryDTO.getPatientId());
        
        try {
            OpticalArchiveDetailVO detailVO = opticalArchiveService.getOpticalArchiveDetail(queryDTO);
            log.info("视光档案详情查询成功: patientId={}", queryDTO.getPatientId());
            return Result.success(detailVO);
        } catch (Exception e) {
            log.error("查询视光档案详情失败: patientId={}, error={}", queryDTO.getPatientId(), e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存视光档案（有则更新，无则创建）
     * 针对四个表进行操作：视光档案主表、视力检查表、视功能检查表、复诊记录表
     *
     * @param createDTO 视光档案数据
     * @return 档案 ID
     */
    @PostMapping
    @Operation(summary = "保存视光档案", description = "保存患者的视光档案信息，有则更新无则创建")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> saveOpticalArchive(@RequestBody @Valid OpticalArchiveCreateDTO createDTO) {
        log.info("保存视光档案请求：patientId={}", createDTO.getPatientId());
            
        try {
            String archiveId = opticalArchiveService.saveOpticalArchive(createDTO);
            log.info("视光档案保存成功：patientId={}, archiveId={}", createDTO.getPatientId(), archiveId);
            return Result.success(archiveId);
        } catch (Exception e) {
            log.error("保存视光档案失败：patientId={}, error={}", createDTO.getPatientId(), e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除视光档案
     * 根据患者ID删除完整的视光档案及相关记录
     *
     * @param patientId 患者ID
     * @return 删除结果
     */
    @DeleteMapping("/{patientId}")
    @Operation(summary = "删除视光档案", description = "根据患者ID删除视光档案及其相关的所有检查记录")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Boolean> deleteOpticalArchive(@PathVariable String patientId) {
        log.info("删除视光档案请求: patientId={}", patientId);
        
        try {
            boolean result = opticalArchiveService.deleteOpticalArchive(patientId);
            log.info("视光档案删除{}: patientId={}", result ? "成功" : "失败", patientId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("删除视光档案失败: patientId={}, error={}", patientId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }

//    /**
//     * 创建复诊记录
//     *
//     * @param createDTO 复诊记录创建DTO
//     * @return 创建结果
//     */
//    @PostMapping("/followup-records")
//    @Operation(summary = "创建复诊记录", description = "为指定患者创建复诊记录")
//    @SaCheckRole(UserType.DOCTOR)
//    public Result<String> createFollowupRecord(@RequestBody @Valid FollowupRecordCreateDTO createDTO) {
//        log.info("创建复诊记录请求: patientId={}", createDTO.getPatientId());
//
//        try {
//            String recordId = followupRecordService.createFollowupRecord(createDTO);
//            log.info("复诊记录创建成功: patientId={}, recordId={}", createDTO.getPatientId(), recordId);
//            return Result.success(recordId);
//        } catch (Exception e) {
//            log.error("创建复诊记录失败: patientId={}, error={}", createDTO.getPatientId(), e.getMessage());
//            return Result.error(e.getMessage());
//        }
//    }
//
//    /**
//     * 创建视力检查记录
//     *
//     * @param createDTO 视力检查记录创建DTO
//     * @return 创建结果
//     */
//    @PostMapping("/vision-examinations")
//    @Operation(summary = "创建视力检查记录", description = "为指定患者创建视力检查记录")
//    @SaCheckRole(UserType.DOCTOR)
//    public Result<String> createVisionExamination(@RequestBody @Valid VisionExaminationCreateDTO createDTO) {
//        log.info("创建视力检查记录请求: patientId={}", createDTO.getPatientId());
//
//        try {
//            String recordId = visionExaminationService.createVisionExamination(createDTO);
//            log.info("视力检查记录创建成功: patientId={}, recordId={}", createDTO.getPatientId(), recordId);
//            return Result.success(recordId);
//        } catch (Exception e) {
//            log.error("创建视力检查记录失败: patientId={}, error={}", createDTO.getPatientId(), e.getMessage());
//            return Result.error(e.getMessage());
//        }
//    }
//
//    /**
//     * 创建视功能检查记录
//     *
//     * @param createDTO 视功能检查记录创建DTO
//     * @return 创建结果
//     */
//    @PostMapping("/visual-function-tests")
//    @Operation(summary = "创建视功能检查记录", description = "为指定患者创建视功能检查记录")
//    @SaCheckRole(UserType.DOCTOR)
//    public Result<String> createVisualFunctionTest(@RequestBody @Valid VisualFunctionTestCreateDTO createDTO) {
//        log.info("创建视功能检查记录请求: patientId={}", createDTO.getPatientId());
//
//        try {
//            String recordId = visualFunctionTestService.createVisualFunctionTest(createDTO);
//            log.info("视功能检查记录创建成功: patientId={}, recordId={}", createDTO.getPatientId(), recordId);
//            return Result.success(recordId);
//        } catch (Exception e) {
//            log.error("创建视功能检查记录失败: patientId={}, error={}", createDTO.getPatientId(), e.getMessage());
//            return Result.error(e.getMessage());
//        }
//    }



    /**
     * 根据 ID 查询复诊记录详情
     *
     * @param recordId 复诊记录 ID
     * @return 复诊记录详情
     */
    @GetMapping("/followup-records/{recordId}")
    @Operation(summary = "查询复诊记录详情", description = "根据复诊记录 ID 查询详细信息")
    @SaCheckRole(UserType.DOCTOR)
    public Result<OpticalArchiveDetailVO.FollowupRecordVO> getFollowupRecordById(@PathVariable String recordId) {
        log.info("查询复诊记录详情请求：recordId={}", recordId);
            
        try {
            OpticalArchiveDetailVO.FollowupRecordVO followupVO = opticalArchiveService.getFollowupRecordById(recordId);
            log.info("复诊记录详情查询成功：recordId={}", recordId);
            return Result.success(followupVO);
        } catch (Exception e) {
            log.error("查询复诊记录详情失败：recordId={}, error={}", recordId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据 ID 查询视功能检查记录详情
     *
     * @param testId 视功能检查记录 ID
     * @return 视功能检查记录详情
     */
    @GetMapping("/visual-function-tests/{testId}")
    @Operation(summary = "查询视功能检查记录详情", description = "根据视功能检查记录 ID 查询详细信息")
    @SaCheckRole(UserType.DOCTOR)
    public Result<OpticalArchiveDetailVO.VisualFunctionTestVO> getVisualFunctionTestById(@PathVariable String testId) {
        log.info("查询视功能检查记录详情请求：testId={}", testId);
            
        try {
            OpticalArchiveDetailVO.VisualFunctionTestVO testVO = opticalArchiveService.getVisualFunctionTestById(testId);
            log.info("视功能检查记录详情查询成功：testId={}", testId);
            return Result.success(testVO);
        } catch (Exception e) {
            log.error("查询视功能检查记录详情失败：testId={}, error={}", testId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据患者 ID 查询当日视功能检查和复诊记录（用于回显）
     *
     * @param patientId 患者 ID
     * @return 包含当日检查记录的 VO
     */
    @GetMapping("/today-records/{patientId}")
    @Operation(summary = "查询当日检查记录", description = "根据患者 ID 查询当日的视功能检查和复诊记录，用于前端回显")
    @SaCheckRole(UserType.DOCTOR)
    public Result<OpticalArchiveDetailVO> getTodayExaminationRecords(
            @PathVariable String patientId){
        LocalDate currentDate = LocalDate.now();
        log.info("查询当日检查记录请求：patientId={}, currentDate={}", patientId, currentDate);
            
        try {
            OpticalArchiveDetailVO result = opticalArchiveService.getTodayExaminationRecords(patientId, currentDate);
            log.info("当日检查记录查询成功：patientId={}", patientId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询当日检查记录失败：patientId={}, error={}", patientId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新历史记录（用于历史档案修改）
     *
     * @param updateDTO 更新数据 DTO
     * @return 更新结果
     */
    @PutMapping("/historical-records")
    @Operation(summary = "更新历史记录", description = "根据各表 ID 更新历史档案记录")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Void> updateHistoricalRecords(@RequestBody @Valid OpticalArchiveUpdateDTO updateDTO) {
        log.info("更新历史记录请求：archiveId={}", updateDTO.getArchiveId());
            
        try {
            opticalArchiveService.updateHistoricalRecords(updateDTO);
            log.info("历史记录更新成功：archiveId={}", updateDTO.getArchiveId());
            return Result.success();
        } catch (Exception e) {
            log.error("更新历史记录失败：archiveId={}, error={}", updateDTO.getArchiveId(), e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 检查患者是否已有视光档案
     *
     * @param patientId 患者 ID
     * @return 是否存在档案
     */
    @GetMapping("/exists/{patientId}")
    @Operation(summary = "检查档案是否存在", description = "检查指定患者是否已创建视光档案")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Boolean> checkArchiveExists(@PathVariable String patientId) {
        log.info("检查档案存在性: patientId={}", patientId);
        
        try {
            OpticalArchiveQueryDTO queryDTO = new OpticalArchiveQueryDTO();
            queryDTO.setPatientId(patientId);
            queryDTO.setIncludeVisionExamination(false);
            queryDTO.setIncludeVisualFunctionTest(false);
            queryDTO.setIncludeFollowupRecord(false);
            
            OpticalArchiveDetailVO detailVO = opticalArchiveService.getOpticalArchiveDetail(queryDTO);
            boolean exists = detailVO != null && detailVO.getId() != null;
            
            log.info("档案存在性检查结果: patientId={}, exists={}", patientId, exists);
            return Result.success(exists);
        } catch (Exception e) {
            // 如果抛出"视光档案不存在"异常，则说明档案不存在
            if (e.getMessage().contains("不存在")) {
                return Result.success(false);
            }
            log.error("检查档案存在性失败: patientId={}, error={}", patientId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}