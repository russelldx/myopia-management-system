package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.vo.DoctorReportVO;
import com.swpu.myopia_management.model.vo.ParentReportVO;
import com.swpu.myopia_management.model.vo.AxialLengthDataPointVO;
import com.swpu.myopia_management.service.ReportService;
import com.swpu.myopia_management.service.GrowthRecordService;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.ReportPrefix;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 综合报告控制器
 * 提供医生端和家长端的综合报告查询功能
 */
@RestController
@RequestMapping("/report")
@Slf4j
@Tag(name = "综合报告", description = "医生端和家长端综合报告查询")
public class ReportController {

    @Resource
    private ReportService reportService;
    
    @Resource
    private RedisService redisService;

    /**
     * 获取家长端综合报告
     */
    @GetMapping("/parent/{patientId}")
    @Operation(summary = "获取家长端综合报告", description = "根据患者ID获取家长端综合报告")
    @SaCheckRole(UserType.PARENT)
    public Result<ParentReportVO> getParentReport(
            @Parameter(description = "患者ID") @PathVariable String patientId) {
        try {
            // 先尝试从缓存获取
            ParentReportVO cachedResult = redisService.get(ReportPrefix.PARENT_REPORT, patientId, ParentReportVO.class);
            if (cachedResult != null) {
                log.info("从缓存中获取家长端综合报告：{}", patientId);
                return Result.success(cachedResult);
            }
            
            ParentReportVO report = reportService.getParentReport(patientId);
            
            // 存入缓存
            redisService.set(ReportPrefix.PARENT_REPORT, patientId, report);
            log.info("家长端综合报告已存入缓存：{}", patientId);
            
            return Result.success(report);
        } catch (Exception e) {
            log.error("获取家长端综合报告失败，patientId: {}", patientId, e);
            return Result.error("获取家长端报告失败: " + e.getMessage());
        }
    }

    /**
     * 获取医生端综合报告
     */
    @GetMapping("/doctor/{patientId}")
    @Operation(summary = "获取医生端综合报告", description = "根据患者ID获取医生端综合报告")
    @SaCheckRole(UserType.DOCTOR)
    public Result<DoctorReportVO> getDoctorReport(
            @Parameter(description = "患者ID") @PathVariable String patientId) {
        try {
            // 先尝试从缓存获取
            DoctorReportVO cachedResult = redisService.get(ReportPrefix.DOCTOR_REPORT, patientId, DoctorReportVO.class);
            if (cachedResult != null) {
                log.info("从缓存中获取医生端综合报告：{}", patientId);
                return Result.success(cachedResult);
            }
            
            DoctorReportVO report = reportService.getDoctorReport(patientId);
            
            // 存入缓存
            redisService.set(ReportPrefix.DOCTOR_REPORT, patientId, report);
            log.info("医生端综合报告已存入缓存：{}", patientId);
            
            return Result.success(report);
        } catch (Exception e) {
            log.error("获取医生端综合报告失败，patientId: {}", patientId, e);
            return Result.error("获取医生端报告失败: " + e.getMessage());
        }
    }

}