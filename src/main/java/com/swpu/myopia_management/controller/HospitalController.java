package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.UpdateHospitalInfoDTO;
import com.swpu.myopia_management.model.vo.*;
import com.swpu.myopia_management.service.HospitalInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * HospitalController
 * 医院信息设置与数据统计
 * @author russell
 * @date 2026/2/10
 */
@RestController
@RequestMapping("/hospital")
@Slf4j
@Tag(name = "医院信息设置与数据统计", description = "医院信息设置与数据统计")
public class HospitalController {
    @Resource
    private HospitalInfoService hospitalInfoService;

    /**
     * 根据医院id获取医院信息
     * @param hospitalId 医院ID
     * @return 医院信息
     */
    @GetMapping("/info")
    @Operation(summary = "根据医院id获取医院信息")
    @SaCheckRole(UserType.DOCTOR)
    public Result<HospitalInfoVO> getHospitalInfo(@RequestParam @Parameter(description = "医院ID") String hospitalId) {
        log.info("获取医院信息：{}", hospitalId);
        HospitalInfoVO hospitalInfoVO = hospitalInfoService.getInfo(hospitalId);
        log.info("医院信息结果：{}", hospitalInfoVO);
        return Result.success(hospitalInfoVO);
    }

    /**
     * 上传logo
     * @param file logo图片
     * @return 地址
     */
    @PostMapping("/upload")
    @Operation(summary = "logo上传")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> uploadLogo(@Parameter(description = "logo图片") @RequestParam MultipartFile file) {
        log.info("上传logo：{}", file);
        FileInfo fileInfo = hospitalInfoService.uploadLogo(file);
        log.info("上传结果：{}", fileInfo);
        return Result.success(fileInfo.getUrl());
    }

    /**
     * 更新医院信息
     * @param updateHospitalInfoDTO 更新医院信息DTO
     * @return 更新结果
     */
    @PutMapping
    @Operation(summary = "更新医院信息")
    @SaCheckRole(UserType.DOCTOR)
    public Result<HospitalInfoVO> updateInfo(@RequestBody @Valid UpdateHospitalInfoDTO updateHospitalInfoDTO) {
        log.info("更新医院信息：{}", updateHospitalInfoDTO);
        HospitalInfoVO hospitalInfoVO = hospitalInfoService.updateInfo(updateHospitalInfoDTO);
        return Result.success(hospitalInfoVO);
    }

    /**
     * 获取今日预约人数
     * @param hospitalId 医院ID
      * @return 今日预约人数
     */
    @GetMapping("/count/appointment/today")
    @Operation(summary = "获取今日预约人数")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Long> getTodayAppointmentCount(@RequestParam @Parameter(description = "医院ID") String hospitalId) {
        log.info("获取今日预约人数");
        Long count = hospitalInfoService.getTodayAppointmentCount(hospitalId);
        log.info("今日预约人数结果：{}", count);
        return Result.success(count);
    }

    /**
     * 获取今日预约详情
     */
    @GetMapping("/detail/appointment/today")
    @Operation(summary = "获取今日预约详情")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<AppointmentVO>> getTodayAppointmentDetail(@RequestParam @Parameter(description = "医院ID") String hospitalId) {
        log.info("获取今日预约详情");
        List<AppointmentVO> list = hospitalInfoService.getTodayAppointmentDetail(hospitalId);
        log.info("今日预约详情结果：{}", list);
        return Result.success(list);
    }

    /**
     * 获取指定日期预约人数
     * @param hospitalId 医院ID
     * @param date 指定日期
     * @return 指定日期预约人数
     */
    @GetMapping("/count/appointment/date")
    @Operation(summary = "获取指定日期预约人数")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Long> getAppointmentCountByDate(@RequestParam @Parameter(description = "医院ID") String hospitalId,
                                                  @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") @Parameter(description = "指定日期,格式（yyyy-MM-dd）") LocalDate date) {
        log.info("获取指定日期预约人数：{}", date);
        Long count = hospitalInfoService.getAppointmentCountByDate(hospitalId, date);
        log.info("指定日期预约人数结果：{}", count);
        return Result.success(count);
    }

    /**
     * 获取本月干预方案数
     * @param hospitalId 医院ID
     * @return 本月干预方案数
     */
    @GetMapping("/count/intervention/monthly")
    @Operation(summary = "获取本月干预方案数")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Long> getMonthlyInterventionCount(@RequestParam @Parameter(description = "医院ID") String hospitalId) {
        log.info("获取医院:{}本月干预方案数", hospitalId);
        Long count = hospitalInfoService.getMonthlyInterventionCountMonthly(hospitalId);
        log.info("本月干预方案数结果：{}", count);
        return Result.success(count);
    }

    /**
     * 获取本月干预方案详情
     */
    @GetMapping("/detail/intervention/monthly")
    @Operation(summary = "获取本月干预方案详情")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<InterventionVO>> getMonthlyInterventionDetail(@RequestParam @Parameter(description = "医院ID") String hospitalId) {
        log.info("获取本月干预方案详情");
        List<InterventionVO> list = hospitalInfoService.getMonthlyInterventionDetail(hospitalId);
        log.info("本月干预方案详情结果：{}", list);
        return Result.success(list);
    }

    /**
     * 获取指定日期干预方案数
     * @param hospitalId 医院ID
     * @param date 指定日期
     * @return 指定日期干预方案数
     */
    @GetMapping("/count/intervention/date")
    @Operation(summary = "获取指定日期干预方案数")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Long> getMonthlyInterventionCount(@RequestParam @Parameter(description = "医院ID") String hospitalId,
                                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") @Parameter(description = "指定日期,格式（yyyy-MM-dd）") LocalDate date) {
        log.info("获取医院:{}干预方案数，{}", hospitalId, date);
        Long count = hospitalInfoService.getMonthlyInterventionCountDaily(hospitalId, date);
        log.info("指定日期干预方案数结果：{}", count);
        return Result.success(count);
    }

    /**
     * 获取今日就诊人数
     */
    @GetMapping("/count/visit/today")
    @Operation(summary = "获取今日就诊人数")
    @SaCheckRole(UserType.DOCTOR)
    public Result<Long> getTodayVisitCount(@RequestParam @Parameter(description = "医院ID") String hospitalId) {
        log.info("获取今日就诊人数");
        Long count = hospitalInfoService.getTodayVisitCount(hospitalId);
        log.info("今日就诊人数：{}", count);
        return Result.success(count);
    }

    /**
     * 获取指定日期间的预约人数趋势
     * @param hospitalId 医院ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 日期内的每日预约人数集合
     */
    @GetMapping("/count/appointment/period")
    @Operation(summary = "获取指定日期间的挂号人数趋势")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<AppointmentTrendVO>> getAppointmentTrendByPeriod(@RequestParam @Parameter(description = "医院ID") String hospitalId,
                                                                        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") @Parameter(description = "开始日期,格式（yyyy-MM-dd）") LocalDate startDate,
                                                                        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") @Parameter(description = "结束日期,格式（yyyy-MM-dd）") LocalDate endDate) {
        log.info("获取医院指定日期间的挂号人数: 医院id：{}", hospitalId);
        List<AppointmentTrendVO> counts = hospitalInfoService.getAppointmentTrendByPeriod(hospitalId, startDate, endDate);
        counts.forEach(count -> log.info("日期：{}，挂号人数：{}", count.getDate(), count.getCount()));
        return Result.success(counts);
    }


    /**
     * 统计当日两种优惠券使用量
     */
//    @GetMapping("/voucherUsageCount")
    @Operation(summary = "统计当日两种优惠券使用量", description = "统计两种优惠券使用量，方便医院进行优惠券使用情况分析(实际根据预约情况统计)")
    @SaCheckRole(UserType.DOCTOR)
    public Result<VoucherUsageCountVO> getVoucherUsageCount() {
        log.info("统计两种优惠券使用量请求");
        try {
            VoucherUsageCountVO result = hospitalInfoService.getVoucherUsageCount();
            log.info("查询结果：检查券使用{}次，训练券使用{}次",
                    result.getCheckVoucherUsageCount(), result.getTrainVoucherUsageCount());
            return Result.success(result);
        } catch (Exception e) {
            log.error("统计两种优惠券使用量失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计本月两种优惠券使用量
     */
//    @GetMapping("/voucherUsageCountMonthly")
    @Operation(summary = "统计本月两种优惠券使用量", description = "统计两种优惠券使用量，方便医院进行优惠券使用情况分析(实际根据预约情况统计)")
    @SaCheckRole(UserType.DOCTOR)
    public Result<VoucherUsageCountVO> getVoucherUsageCountMonthly() {
        log.info("统计两种优惠券使用量请求");
        try {
            VoucherUsageCountVO result = hospitalInfoService.getVoucherUsageCountMonthly();
            log.info("查询结果：检查券使用{}次，训练券使用{}次",
                    result.getCheckVoucherUsageCount(), result.getTrainVoucherUsageCount());
            return Result.success(result);
        } catch (Exception e) {
            log.error("统计两种优惠券使用量失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计该医院两种优惠券使用总量
     */
//    @GetMapping("/voucherUsageCountTotal")
    @Operation(summary = "统计该医院两种优惠券使用总量", description = "统计两种优惠券使用量，方便医院进行优惠券使用情况分析(实际根据预约情况统计)")
    @SaCheckRole(UserType.DOCTOR)
    public Result<VoucherUsageCountVO> getVoucherUsageCountTotal() {
        log.info("统计两种优惠券使用量请求");
        try {
            VoucherUsageCountVO result = hospitalInfoService.getVoucherUsageCountTotal();
            log.info("查询结果：检查券使用{}次，训练券使用{}次",
                    result.getCheckVoucherUsageCount(), result.getTrainVoucherUsageCount());
            return Result.success(result);
        } catch (Exception e) {
            log.error("统计两种优惠券使用量失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

}
