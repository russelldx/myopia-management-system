package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.InterventionGenerateDTO;
import com.swpu.myopia_management.model.vo.DictionaryVO;
import com.swpu.myopia_management.model.vo.InterventionVO;
import com.swpu.myopia_management.service.DictionaryService;
import com.swpu.myopia_management.service.TreatmentPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * InterventionController
 * 干预方案控制器
 * @author russell
 * @date 2026/2/5
 */
@RestController
@RequestMapping("/intervention")
@Slf4j
@Tag(name = "干预方案管理", description = "干预方案管理，包含双端干预方案查询、生成、更新、计算轴率比、返回各种类型字典")
@Validated
public class InterventionController {

    @Resource
    private TreatmentPlanService treatmentPlanService;

    @Resource
    private DictionaryService dictionaryService;


    /**
     * 家长端查询最新一次干预方案
     * @param patientId 患者id
     * @return 干预方案
     */
    @GetMapping("/query/latest")
    @Operation(summary = "家长端查询最新一次干预方案")
    @SaCheckRole(UserType.PARENT)
    public Result<InterventionVO> queryLatestInterventionPlan(@RequestParam @Parameter(description = "患者id") String patientId) {
        log.info("查询最新一次干预方案：{}", patientId);
        InterventionVO interventionVO = treatmentPlanService.queryLatestInterventionPlan(patientId);
        log.info("最新干预方案：{}", interventionVO);
        return Result.success(interventionVO);
    }

    /**
     * 家长端查看历史干预记录列表
     */
    @GetMapping("/query/history")
    @Operation(summary = "家长端查看历史干预记录列表")
    @SaCheckRole(UserType.PARENT)
    public Result<List<InterventionVO>> queryHistoryInterventionPlans(@RequestParam @Parameter(description = "患者 id") String patientId) {
        log.info("查询历史干预记录列表，患者 id：{}", patientId);
        List<InterventionVO> interventionVOList = treatmentPlanService.queryHistoryInterventionPlans(patientId);
        log.info("历史干预记录列表：{}", interventionVOList);
        return Result.success(interventionVOList);
    }
    
    /**
     * 根据 ID 查询干预记录
     */
    @GetMapping("/query/byId")
    @Operation(summary = "根据 ID 查询干预记录")
    @SaCheckRole(value = {UserType.DOCTOR, UserType.PARENT}, mode = SaMode.OR)
    public Result<InterventionVO> queryInterventionPlanById(@RequestParam @Parameter(description = "干预记录 ID") String id) {
        log.info("根据 ID 查询干预记录，ID：{}", id);
        InterventionVO interventionVO = treatmentPlanService.queryInterventionPlanById(id);
        log.info("干预记录：{}", interventionVO);
        return Result.success(interventionVO);
    }

    /**
     *  医院、家长端干预方案查询
     *  @return 干预方案
     */
    @GetMapping("/query")
    @Operation(summary = "医院、家长端干预方案查询")
    @SaCheckRole(value = {UserType.DOCTOR, UserType.PARENT}, mode = SaMode.OR)
    public Result<InterventionVO> queryInterventionPlan(@RequestParam @Parameter(description = "患者id") String patientId, @RequestParam @Parameter(description = "预约记录ID") String appointmentScheduleId) {
        log.info("干预方案查询，患者ID：{}, 预约记录ID：{}", patientId, appointmentScheduleId);
        InterventionVO interventionVO = treatmentPlanService.queryInterventionPlan(patientId, appointmentScheduleId);
        log.info("干预方案：{}", interventionVO);
        return Result.success(interventionVO);
    }


    /**
     * 生成干预方案
     * @param interventionGenerateDTO 干预生成参数
     * @return 干预方案
     */
    @PostMapping("/generate")
    @Operation(summary = "生成干预方案")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> generateInterventionPlan(@RequestBody @Valid InterventionGenerateDTO interventionGenerateDTO) {
        log.info("生成干预方案：{}", interventionGenerateDTO);
        treatmentPlanService.generateInterventionPlan(interventionGenerateDTO);
        return Result.success();
    }


    @PutMapping("/update")
    @Operation(summary = "更新干预方案")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> updateInterventionPlan(@RequestBody @Valid InterventionGenerateDTO interventionGenerateDTO) {
        log.info("更新干预方案：{}", interventionGenerateDTO);
        treatmentPlanService.updateInterventionPlan(interventionGenerateDTO);
        return Result.success();
    }

    /**
     * 计算轴率比
     * @param axisLength 眼轴长度
     * @param cornealCurvature 角膜曲率
     */
    @GetMapping("/calculateAxisRateRatio")
    @Operation(summary = "计算轴率比")
    @SaCheckRole(UserType.DOCTOR)
    public Result<BigDecimal> calculateAxisRateRatio(
            @RequestParam @Parameter(description = "眼轴长度") Double axisLength,
            @RequestParam @Parameter(description = "角膜曲率") Double cornealCurvature) {
        log.info("计算轴率比, 眼轴长度：{}, 角膜曲率：{}", axisLength, cornealCurvature);
        return Result.success(treatmentPlanService.calculateAxisRateRatio(axisLength, cornealCurvature));
    }


    /**
     * 返回诊断类型字典
     */
    @GetMapping("/dictionary/diagnosisType")
    @Operation(summary = "返回诊断类型字典")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getDiagnosisTypeDictionary() {
        log.info("请求诊断类型字典");
        List<DictionaryVO> diagnosisTypeDictionary = dictionaryService.getDiagnosisTypeDictionary();
        log.info("{}", diagnosisTypeDictionary);
        return Result.success(diagnosisTypeDictionary);
    }


    /**
     * 光学干预(有近视)字典
     */
    @GetMapping("/dictionary/optical/withMyopia")
    @Operation(summary = "返回光学干预字典(有近视)", description = "散光、远视似乎也能用角膜镜？")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getOpticalDictionaryWithMyopia() {
        log.info("光学干预（有近视）字典");
        List<DictionaryVO> opticalDictionary = dictionaryService.getOpticalDictionaryWithMyopia();
        log.info("{}", opticalDictionary);
        return Result.success(opticalDictionary);
    }
    /**
     * 光学干预(无近视)字典
     */
    @GetMapping("/dictionary/optical/withoutMyopia")
    @Operation(summary = "返回光学干预字典(无近视)")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getOpticalDictionaryWithoutMyopia() {
        log.info("光学干预（无近视）字典");
        List<DictionaryVO> opticalDictionary = dictionaryService.getOpticalDictionaryWithoutMyopia();
        log.info("{}", opticalDictionary);
        return Result.success(opticalDictionary);
    }

    /**
     * 药物干预字典
     */
    @GetMapping("/dictionary/drug")
    @Operation(summary = "返回药物干预字典")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getDrugDictionary() {
        log.info("药物干预字典");
        List<DictionaryVO> drugDictionary = dictionaryService.getDrugDictionary();
        log.info("{}", drugDictionary);
        return Result.success(drugDictionary);
    }

    /**
     * 视觉训练字典
     */
    @GetMapping("/dictionary/visualTraining")
    @Operation(summary = "返回视觉训练字典")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getVisualTrainingDictionary() {
        log.info("视觉训练字典");
        List<DictionaryVO> visualTrainingDictionary = dictionaryService.getVisualTrainingDictionary();
        log.info("{}", visualTrainingDictionary);
        return Result.success(visualTrainingDictionary);
    }

    /**
     * 环境干预字典
     */
    @GetMapping("/dictionary/environment")
    @Operation(summary = "返回环境干预字典")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getEnvironmentDictionary() {
        log.info("环境干预字典");
        List<DictionaryVO> environmentDictionary = dictionaryService.getEnvironmentDictionary();
        log.info("{}", environmentDictionary);
        return Result.success(environmentDictionary);
    }

    /**
     * 复查时间字典
     */
    @GetMapping("/dictionary/reviewTime")
    @Operation(summary = "返回复查时间字典")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getReviewTimeDictionary() {
        log.info("复查时间字典");
        List<DictionaryVO> recheckTimeDictionary = dictionaryService.getReviewTimeDictionary();
        log.info("{}", recheckTimeDictionary);
        return Result.success(recheckTimeDictionary);
    }

    /**
     * 干预类型字典
     */
    @GetMapping("/dictionary/treatmentType")
    @Operation(summary = "返回干预类型字典")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<DictionaryVO>> getTreatmentTypeDictionary() {
        log.info("干预类型字典");
        List<DictionaryVO> treatmentTypeDictionary = dictionaryService.getTreatmentTypeDictionary();
        log.info("{}", treatmentTypeDictionary);
        return Result.success(treatmentTypeDictionary);
    }
}
