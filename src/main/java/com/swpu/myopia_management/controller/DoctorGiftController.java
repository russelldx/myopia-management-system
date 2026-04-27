package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.vo.PatientServiceTypeVO;
import com.swpu.myopia_management.model.vo.GiftGroupStatisticsVO;
import com.swpu.myopia_management.service.GiftService;
import com.swpu.myopia_management.service.GiftStatisticsService;
import com.swpu.myopia_management.service.ParentGiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生端公益礼包管理控制器
 * 提供医生端公益礼包查询、发放、撤销功能
 */
@RestController
@RequestMapping("/doctor/gifts")
@Tag(name = "医生端公益礼包管理", description = "提供医生端公益礼包查询、发放、撤销、统计功能")
@Slf4j
@Validated
public class DoctorGiftController {

    @Resource
    private GiftService giftService;

    @Resource
    private ParentGiftService parentGiftService;

    @Resource
    private GiftStatisticsService giftStatisticsService;

    /**
     * 查询该患者可领取的公益礼包
     */
    @GetMapping("/serviceTypes")
    @Operation(summary = "查询可发放的公益礼包列表", description = "根据患者ID查询可以给该患者发放的公益礼包，返回结果包含是否已发放标记")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<PatientServiceTypeVO>> getPublicityPackages(@Parameter(description = "患者id") @RequestParam String patientId) {
        log.info("查询可发放的公益礼包列表: patientId={}", patientId);
        try {
            return Result.success(giftService.getPatientServiceTypes(patientId));
        } catch (BusinessException e) {
            log.error("查询该患者可领取的公益礼包失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 给患者发放公益礼包领取资格
     */
    @PutMapping("/serviceTypes")
    @Operation(summary = "给患者发放公益礼包领取资格", description = "根据患者ID和公益礼包ID给患者发放公益礼包领取资格")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> grantPublicityPackage(@Parameter(description = "患者id") @RequestParam String patientId,
                                               @Parameter(description = "公益礼包id") @RequestParam Long serviceTypeId) {
        log.info("给患者发放公益礼包领取资格请求: patientId={}, serviceTypeId={}", patientId, serviceTypeId);
        parentGiftService.grantPublicityPackage(patientId, serviceTypeId);
        return Result.success();
    }

    /**
     * 撤销患者公益礼包领取资格
     */
    @DeleteMapping("/serviceTypes")
    @Operation(summary = "撤销患者公益礼包领取资格", description = "根据患者ID和公益礼包ID撤销患者公益礼包领取资格（已使用的不允许撤销）")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> revokePublicityPackage(@Parameter(description = "患者id") @RequestParam String patientId,
                                                 @Parameter(description = "公益礼包id") @RequestParam Long serviceTypeId) {
        log.info("撤销患者公益礼包领取资格请求: patientId={}, serviceTypeId={}", patientId, serviceTypeId);
        parentGiftService.revokePublicityPackage(patientId, serviceTypeId);
        return Result.success();
    }

    /**
     * 核销公益礼包
     */
    @PutMapping("/verify")
    @Operation(summary = "核销公益礼包", description = "医生通过输入券码核销公益礼包，核销人和核销地点可手动输入，不填则分别默认为当前登录医生姓名和所属机构")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> verifyGift(@Parameter(description = "券码") @RequestParam String voucherCode,
                                     @Parameter(description = "核销人（可选）") @RequestParam(required = false) String verifier,
                                     @Parameter(description = "核销地点（可选）") @RequestParam(required = false) String verifyLocation) {
        log.info("核销公益礼包请求: voucherCode={}, verifier={}, verifyLocation={}", voucherCode, verifier, verifyLocation);
        parentGiftService.verifyGift(voucherCode, verifier, verifyLocation);
        return Result.success();
    }

    /**
     * 医院端今日公益礼包核销统计（按分组展示）
     */
    @GetMapping("/verify/statistics")
    @Operation(summary = "今日公益礼包核销统计", description = "按分组统计当前医生所在机构今日的公益礼包核销情况")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<GiftGroupStatisticsVO>> getVerifyStatisticsToday() {
        log.info("医院端查询今日公益礼包核销统计");
        return Result.success(giftStatisticsService.getDoctorVerifyStatisticsToday());
    }

    /**
     * 医院端本月公益礼包核销统计（按分组展示）
     */
    @GetMapping("/verify/statistics/monthly")
    @Operation(summary = "本月公益礼包核销统计", description = "按分组统计当前医生所在机构本月的公益礼包核销情况")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<GiftGroupStatisticsVO>> getVerifyStatisticsMonthly() {
        log.info("医院端查询本月公益礼包核销统计");
        return Result.success(giftStatisticsService.getDoctorVerifyStatisticsMonthly());
    }

    /**
     * 医院端公益礼包核销统计总量（按分组展示）
     */
    @GetMapping("/verify/statistics/total")
    @Operation(summary = "公益礼包核销统计总量", description = "按分组统计当前医生所在机构公益礼包核销总量")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<GiftGroupStatisticsVO>> getVerifyStatisticsTotal() {
        log.info("医院端查询公益礼包核销统计总量");
        return Result.success(giftStatisticsService.getDoctorVerifyStatisticsTotal());
    }
}
