package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.PatientListQueryDTO;
import com.swpu.myopia_management.model.dto.PatientQueryCommonDTO;
import com.swpu.myopia_management.model.vo.*;
import com.swpu.myopia_management.service.MessageService;
import com.swpu.myopia_management.service.OpticalArchiveService;
import com.swpu.myopia_management.service.PatientService;
import com.swpu.myopia_management.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者管理控制器
 * 提供患者相关的查询功能
 */
@RestController
@RequestMapping("/doctor/patients")
@Tag(name = "医生端患者管理", description = "提供患者信息查询、叫号、开始诊疗相关功能")
@Slf4j
@Validated
public class PatientController {

    private final PatientService patientService;

    @Resource
    private MessageService messageService;

    @Resource
    private ReservationService reservationService;

    @Resource
    private OpticalArchiveService opticalArchiveService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * 分页查询医院所有已接诊的患者列表
     * @return 分页结果
     */
    @PostMapping("/patients/admitted")
    @Operation(summary = "分页查询已接诊患者列表", description = "通过预约记录作为中间表查询已就诊的患者，去重处理")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Page<PatientSimpleVO>> getAdmittedPatients(@Valid @RequestBody PatientListQueryDTO queryDTO) {
        log.info("查询已接诊患者列表请求: current={}, size={}, patientName={}, phone={}",queryDTO.getCurrent(), queryDTO.getSize(), queryDTO.getPatientName(), queryDTO.getPhone());
        try {
            return Result.success(patientService.getAdmittedPatients(queryDTO));
        } catch (Exception e) {
            log.error("查询已接诊患者列表失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 开始诊疗
     * @param patientId 患者id
     * @param appointmentId 预约记录id
     */
    @PutMapping("/patients/startTreatment")
    @Operation(summary = "开始诊疗", description = "开始诊疗患者，更新患者状态为诊疗中")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> startTreatment(@Parameter(description = "患者id") @RequestParam String patientId,
                                    @Parameter(description = "预约记录id") @RequestParam String appointmentId) {
        log.info("开始诊疗请求: patientId={}, appointmentId={}", patientId, appointmentId);
        opticalArchiveService.startTreatment(patientId, appointmentId);
        return Result.success();
    }

    /**
     * 结束诊疗
     * @param patientId 患者id
     * @param appointmentId 预约记录id
     */
    @PutMapping("/patients/finishTreatment")
    @Operation(summary = "结束诊疗", description = "更新预约记录状态为已就诊，只能更改处于就诊中的记录")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> finishTreatment(@Parameter(description = "患者id") @RequestParam String patientId,
                                        @Parameter(description = "预约记录id") @RequestParam String appointmentId) {
        log.info("结束诊疗请求: patientId={}, appointmentId={}", patientId, appointmentId);
        reservationService.finishTreatment(patientId, appointmentId);
        return Result.success();
    }


    /**
     * 查询患者列表
     * @param queryDTO 查询条件
     */
    @PostMapping("/patients")
    @Operation(summary = "查询预约患者列表", description = "通用查询患者列表,支持分页查询(查询时如果不指定就诊状态，则每个患者只展示所有状态中最新一条记录)")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Page<PatientVO>> getPatientList(@Valid @RequestBody PatientQueryCommonDTO queryDTO) {
        log.info("查询患者列表请求: {}", queryDTO);
        Page<PatientVO> patientList = patientService.getPatientList(queryDTO);
        return Result.success(patientList);
    }

    /**
     * 查询学校列表
     * @return 学校列表
     */
    @GetMapping("/schools")
    @Operation(summary = "学校列表", description = "查询所有学校名称和id,用于根据学校筛选患者")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<SchoolVO>> getSchoolList() {
        log.info("查询学校列表请求");
        try {
            return Result.success(patientService.getSchoolList());
        } catch (Exception e) {
            log.error("查询学校列表失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 医生叫号
     */
    @GetMapping("/patients/call/{patientId}")
    @Operation(summary = "医生叫号", description = "向患者的家长端发送叫号通知")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> callPatient(@Parameter(description = "患者id") @PathVariable String patientId) {
        log.info("医生叫号请求: patientId={}", patientId);
        messageService.callPatient(patientId);
        return Result.success();
    }


    /**
     *  根据预约id获取对应的优惠券使用详情
     */
//    @GetMapping("/voucherUsageDetail")
    @Operation(summary = "获取患者使用的优惠券详情", description = "根据预约id获取对应的优惠券使用详情，方便医院进行核销")
    @SaCheckRole(UserType.DOCTOR)
    public Result<VoucherUsagelVO> getVoucherUsageDetail(@Parameter(description = "预约id") @RequestParam("appointmentId") String appointmentId) {
        log.info("根据预约id获取对应的优惠券使用详情请求: appointmentId={}", appointmentId);
        try {
            return Result.success(patientService.getVoucherUsageDetail(appointmentId));
        } catch (Exception e) {
            log.error("根据预约id获取对应的优惠券使用详情失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据患者IDs批量获取最近检查日期
     */
    @PostMapping("/patients/lastCheckupDates")
    @Operation(summary = "批量获取患者最近检查日期", description = "根据患者ID列表批量获取每个患者的最近检查日期")
    @SaCheckRole(UserType.DOCTOR)
    public Result<java.util.Map<String, java.time.LocalDate>> getLastCheckupDates(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "患者ID列表") 
            @RequestBody java.util.List<String> patientIds) {
        log.info("批量获取患者最近检查日期请求: patientIds数量={}", patientIds != null ? patientIds.size() : 0);
        try {
            java.util.Map<String, java.time.LocalDate> result = patientService.getLastCheckupDates(patientIds);
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量获取患者最近检查日期失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

}
