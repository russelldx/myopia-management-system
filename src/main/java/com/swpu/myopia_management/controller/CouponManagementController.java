package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.collection.CollectionUtil;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.common.ResultCode;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.SendCouponRequestDTO;
import com.swpu.myopia_management.model.vo.VoucherVO;
import com.swpu.myopia_management.service.VoucherService;
import com.swpu.myopia_management.task.VoucherTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.validation.annotation.Validated;


import org.springframework.web.bind.annotation.*;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * CouponManagementController
 * 优惠券
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃，相关接口已停用
 */
@Deprecated
@RestController
//@RequestMapping("/coupon")
@Slf4j
@Tag(name = "优惠券管理", description = "机构发放、查看优惠券")
@Validated
public class CouponManagementController {

    @Resource
    private VoucherService voucherService;

    @Resource
    private VoucherTask voucherTask;

    /**
     * 发放优惠券
     */
    @PostMapping("/send")
    @Operation(summary = "医院发放(更新)优惠券")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> sendCoupon(@RequestBody @Valid SendCouponRequestDTO requestDTO) {
        log.info("发放优惠券请求：{}", requestDTO);
        try {
            voucherService.sendCoupon(requestDTO);
        } catch (DataIntegrityViolationException e) {
            log.info("当前版本只支持管理员发放优惠券:{}", e.getMessage());
            return Result.error( "当前版本只支持管理员发放优惠券");
        } catch (BusinessException businessException) {
            return Result.error(businessException.getMessage());
        }
        log.info("发放优惠券成功");
        return Result.success();
    }

    /**
     * 获取机构已发放优惠券列表
     * @param institutionId 机构ID
     * @return 优惠券列表
     */
    @GetMapping("/getVouchers")
    @Operation(summary = "获取机构已发放优惠券列表")
    @SaCheckRole(value = {UserType.ADMIN, UserType.PARENT, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<List<VoucherVO>> getVouchers(
            @RequestParam(required = false) @Parameter(description = "优惠券所属机构ID(为空则获取所有机构的优惠券)")
            String institutionId) {

        log.info("获取{}机构优惠券列表", institutionId == null ? "所有" : institutionId);
        List<VoucherVO> vouchers = voucherService.getVouchers(institutionId);
//        if (CollectionUtil.isEmpty(vouchers)) {
//            return Result.error(ResultCode.NOT_FOUND.getCode(), "机构暂未发放优惠券");
//        }
        log.info("获取优惠券列表成功，列表：{}", vouchers);
        return Result.success(vouchers);
    }
}
