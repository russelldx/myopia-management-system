package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.entity.Gift;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.vo.*;
import com.swpu.myopia_management.service.GiftService;
import com.swpu.myopia_management.service.GiftStatisticsService;
import com.swpu.myopia_management.service.ParentGiftService;
import com.swpu.myopia_management.util.SessionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 管理员端公益礼包控制器
 * 包含统计查询、患者管理、礼包发放/撤销功能
 */
@RestController
@RequestMapping("/admin/gifts")
@Tag(name = "管理员端公益礼包管理", description = "管理员统计公益礼包，区域管理员仅查看本区域数据；可给患者发放/撤销公益礼包领取资格")
@Slf4j
public class AdminGiftController {

    @Resource
    private GiftService giftService;

    @Resource
    private ParentGiftService parentGiftService;

    @Resource
    private GiftStatisticsService giftStatisticsService;

    // ==================== 统计查询 ====================

    /**
     * 统计今日公益礼包领取和核销情况
     */
    @GetMapping("/statistics")
    @Operation(summary = "今日公益礼包统计", description = "统计今日公益礼包领取和核销情况，区域管理员仅查看本区域数据")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<GiftStatisticsVO> getStatisticsToday() {
        String areaCode = resolveAreaCode();
        log.info("管理员查询今日公益礼包统计, areaCode={}", areaCode);
        return Result.success(giftStatisticsService.getAdminStatisticsToday(areaCode));
    }

    /**
     * 统计本月公益礼包领取和核销情况
     */
    @GetMapping("/statistics/monthly")
    @Operation(summary = "本月公益礼包统计", description = "统计本月公益礼包领取和核销情况，区域管理员仅查看本区域数据")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<GiftStatisticsVO> getStatisticsMonthly() {
        String areaCode = resolveAreaCode();
        log.info("管理员查询本月公益礼包统计, areaCode={}", areaCode);
        return Result.success(giftStatisticsService.getAdminStatisticsMonthly(areaCode));
    }

    /**
     * 统计公益礼包领取和核销总量
     */
    @GetMapping("/statistics/total")
    @Operation(summary = "公益礼包统计总量", description = "统计公益礼包领取和核销总量，区域管理员仅查看本区域数据")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<GiftStatisticsVO> getStatisticsTotal() {
        String areaCode = resolveAreaCode();
        log.info("管理员查询公益礼包统计总量, areaCode={}", areaCode);
        return Result.success(giftStatisticsService.getAdminStatisticsTotal(areaCode));
    }

    /**
     * 分页查询核销记录列表
     */
    @GetMapping("/statistics/verify-records")
    @Operation(summary = "核销记录列表", description = "分页查询核销记录详情，区域管理员仅查看本区域数据")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<IPage<GiftVerifyRecordVO>> getVerifyRecords(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "分组ID（可选）") @RequestParam(required = false) String groupId,
            @Parameter(description = "礼包ID（可选）") @RequestParam(required = false) Long giftId) {
        String areaCode = resolveAreaCode();
        log.info("管理员查询核销记录列表: pageNum={}, pageSize={}, groupId={}, giftId={}, areaCode={}", pageNum, pageSize, groupId, giftId, areaCode);
        return Result.success(giftStatisticsService.getVerifyRecordPage(pageNum, pageSize, groupId, giftId, areaCode));
    }

    /**
     * 分页查询领取记录列表
     */
    @GetMapping("/statistics/claim-records")
    @Operation(summary = "领取记录列表", description = "分页查询领取记录详情，区域管理员仅查看本区域数据")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<IPage<GiftClaimRecordVO>> getClaimRecords(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "分组ID（可选）") @RequestParam(required = false) String groupId,
            @Parameter(description = "礼包ID（可选）") @RequestParam(required = false) Long giftId) {
        String areaCode = resolveAreaCode();
        log.info("管理员查询领取记录列表: pageNum={}, pageSize={}, groupId={}, giftId={}, areaCode={}", pageNum, pageSize, groupId, giftId, areaCode);
        return Result.success(giftStatisticsService.getClaimRecordPage(pageNum, pageSize, groupId, giftId, areaCode));
    }

    /**
     * 导出核销记录Excel
     */
    @GetMapping("/statistics/verify-records/export")
    @Operation(summary = "导出核销记录Excel", description = "导出核销记录为Excel文件，区域管理员仅导出本区域数据。传入分组ID则文件名带分组名称，传入礼包ID则带礼包名称")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public void exportVerifyRecords(
            @Parameter(description = "分组ID（可选）") @RequestParam(required = false) String groupId,
            @Parameter(description = "礼包ID（可选）") @RequestParam(required = false) Long giftId,
            HttpServletResponse response) {
        try {
            String areaCode = resolveAreaCode();
            log.info("管理员导出核销记录: groupId={}, giftId={}, areaCode={}", groupId, giftId, areaCode);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = buildExportFileName(groupId, giftId);
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            giftStatisticsService.exportAdminVerifyRecords(groupId, giftId, areaCode, response.getOutputStream());
            log.info("管理员导出核销记录成功, fileName={}", fileName);
        } catch (Exception e) {
            log.error("导出核销记录失败", e);
        }
    }

    // ==================== 患者管理 & 礼包发放 ====================

    /**
     * 分页查询患者列表（含研究分组）
     */
    @GetMapping("/patients")
    @Operation(summary = "已分组患者列表（限区域管理）", description = "分页查询已经分过组的患者列表")
    @SaCheckRole(UserType.AREA_ADMIN)
    public Result<IPage<AreaPatientWithGroupVO>> getPatientList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize) {
        String areaCode = resolveAreaCode();
        log.info("管理员查询患者列表: pageNum={}, pageSize={}, areaCode={}", pageNum, pageSize, areaCode);
        return Result.success(giftService.getPatientListByArea(areaCode, pageNum, pageSize));
    }

    /**
     * 查询某患者可发放的公益礼包列表
     */
    @GetMapping("/serviceTypes")
    @Operation(summary = "查询患者可发放的公益礼包列表（限区域管理）", description = "根据患者ID查询可以给该患者发放的公益礼包（按其研究分组匹配），返回结果包含是否已发放标记")
    @SaCheckRole(UserType.AREA_ADMIN)
    public Result<List<PatientServiceTypeVO>> getServiceTypes(
            @Parameter(description = "患者ID", required = true) @RequestParam String patientId) {
        log.info("查询可发放的公益礼包列表: patientId={}", patientId);
        return Result.success(giftService.getPatientServiceTypes(patientId));
    }

    /**
     * 给患者发放公益礼包领取资格
     */
    @PutMapping("/serviceTypes")
    @Operation(summary = "给患者发放公益礼包领取资格（限区域管理）", description = "根据患者ID和公益礼包ID给患者发放公益礼包领取资格")
    @SaCheckRole(UserType.AREA_ADMIN)
    public Result<String> grantPublicityPackage(
            @Parameter(description = "患者ID") @RequestParam String patientId,
            @Parameter(description = "公益礼包ID") @RequestParam Long serviceTypeId) {
        log.info("给患者发放公益礼包领取资格请求: patientId={}, serviceTypeId={}", patientId, serviceTypeId);
        parentGiftService.grantPublicityPackage(patientId, serviceTypeId);
        return Result.success();
    }

    /**
     * 撤销患者公益礼包领取资格
     */
    @DeleteMapping("/serviceTypes")
    @Operation(summary = "撤销患者公益礼包领取资格（限区域管理）", description = "根据患者ID和公益礼包ID撤销患者公益礼包领取资格（已使用的不可撤销）")
    @SaCheckRole(UserType.AREA_ADMIN)
    public Result<String> revokePublicityPackage(
            @Parameter(description = "患者ID") @RequestParam String patientId,
            @Parameter(description = "公益礼包ID") @RequestParam Long serviceTypeId) {
        log.info("撤销患者公益礼包领取资格请求: patientId={}, serviceTypeId={}", patientId, serviceTypeId);
        parentGiftService.revokePublicityPackage(patientId, serviceTypeId);
        return Result.success();
    }

    // ==================== 私有方法 ====================

    /**
     * 解析当前管理员的区域代码
     * 超级管理员返回 null（查看全部），区域管理员返回其 areaCode
     * 注意：发放相关功能仅限区域管理员使用
     */
    private String resolveAreaCode() {
        String role = StpUtil.getRoleList().stream().findFirst().orElse("");
        if (UserType.AREA_ADMIN.equals(role)) {
            Object userInfo = SessionUtil.getUserInfo();
            if (userInfo instanceof User user) {
                return user.getAreaCode();
            }
        }
        return null;
    }

    /**
     * 构建导出文件名
     * 优先使用礼包名称（giftId），其次使用分组名称（groupId），默认"核销记录"
     */
    private String buildExportFileName(String groupId, Long giftId) {
        String suffix = null;
        if (giftId != null) {
            Gift gift = giftService.getById(giftId);
            if (gift != null && gift.getGiftName() != null) {
                suffix = gift.getGiftName();
            }
        }
        if (suffix == null && groupId != null) {
            Gift gift = giftService.lambdaQuery()
                    .eq(Gift::getGroupId, groupId)
                    .last("LIMIT 1")
                    .one();
            if (gift != null && gift.getServiceName() != null) {
                suffix = gift.getServiceName();
            }
        }
        String name = suffix != null ? "核销记录-" + suffix : "核销记录";
        return URLEncoder.encode(name, StandardCharsets.UTF_8) + ".xlsx";
    }
}
