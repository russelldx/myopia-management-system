package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.ReceiveVoucherRequestDTO;
import com.swpu.myopia_management.model.vo.UserVoucherVO;
import com.swpu.myopia_management.service.UserVoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UserCouponController
 * 用户优惠券操作
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃，相关接口已停用
 */
@Deprecated
@RestController
//@RequestMapping("/user/coupon")
@Slf4j
@Validated
@Tag(name = "用户优惠券操作", description = "用户领取、查看优惠券")
public class UserCouponController {

    @Resource
    private UserVoucherService userVoucherService;

    /**
     * 用户领取优惠券
     *
     * @param requestDTO 领取优惠券请求DTO
     */
    @PostMapping("/receive")
    @Operation(summary = "用户领取优惠券")
    @SaCheckRole(UserType.PARENT)
    public Result<String> receiveCoupon(@RequestBody @Valid ReceiveVoucherRequestDTO requestDTO) {
        log.info("用户领取优惠券：{}", requestDTO);
        userVoucherService.receiveVoucher(requestDTO);
        return Result.success();
    }

    /**
     * 用户查看优惠券
     * @return 用户优惠券列表
     */
    @GetMapping("/view")
    @Operation(summary = "用户查看已领取的优惠券", description = "查看可领取优惠券使用/coupon/getVouchers接口")
    @SaCheckRole(UserType.PARENT)
    public Result<List<UserVoucherVO>> viewCoupon() {
        log.info("用户查看优惠券");
        List<UserVoucherVO> list = userVoucherService.viewVouchers();
        log.info("用户优惠券列表：{}", list);
        return Result.success(list);
    }
}
