package com.swpu.myopia_management.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.common.ResultCode;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.vo.ParentGiftVO;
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
 * ParentGIftController
 * 家长端公益礼包管理
 *
 * @author russell
 * @date 2026/4/11
 */
@RestController
@RequestMapping("/parentGift")
@Tag(name = "家长端公益礼包管理")
@Slf4j
@Validated
public class ParentGIftController {

    @Resource
    private ParentGiftService parentGiftService;


    /**
     * 查看可领取礼包列表
     */
    @GetMapping("/claimable")
    @Operation(summary = "查看可领取礼包列表", description = "家长查看已获得资格但未领取的礼包列表")
    public Result<List<ParentGiftVO>> getClaimableGifts() {
        log.info("家长查看可领取礼包列表");
        try {
            return Result.success(parentGiftService.getClaimableGifts(StpUtil.getLoginIdAsString()));
        } catch (Exception e) {
            log.error("查询可领取礼包列表失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查看已领取礼包列表
     */
    @GetMapping("/claimed")
    @Operation(summary = "查看已领取礼包列表", description = "家长查看已领取或已使用的礼包列表")
    public Result<List<ParentGiftVO>> getClaimedGifts() {
        log.info("家长查看已领取礼包列表");
        try {
            return Result.success(parentGiftService.getClaimedGifts(StpUtil.getLoginIdAsString()));
        } catch (Exception e) {
            log.error("查询已领取礼包列表失败: error={}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查看礼包详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查看礼包详情", description = "家长查看单个礼包的详细信息")
    public Result<ParentGiftVO> getGiftDetail(@Parameter(description = "礼包ID") @PathVariable Long id) {
        log.info("家长查看礼包详情: id={}", id);
        try {
            return Result.success(parentGiftService.getGiftDetail(id));
        } catch (BusinessException e) {
            log.error("查询礼包详情失败: error={}", e.getMessage());
            if (e.getCode().equals(ResultCode.NOT_FOUND.getCode())) {
                return Result.error(ResultCode.NOT_FOUND.getCode(), e.getMessage());
            }
            return Result.error(e.getMessage());
        }
    }

    /**
     * 领取礼包
     */
    @PutMapping("/{id}/claim")
    @Operation(summary = "领取礼包", description = "家长领取礼包，将状态从未领取改为已领取")
    public Result<String> claimGift(@Parameter(description = "礼包记录ID") @PathVariable Long id) {
        log.info("家长领取礼包: id={}", id);
        try {
            parentGiftService.claimGift(id);
            return Result.success("领取成功");
        } catch (BusinessException e) {
            log.error("领取礼包失败: error={}", e.getMessage());
            if (e.getCode().equals(ResultCode.NOT_FOUND.getCode())) {
                return Result.error(ResultCode.NOT_FOUND.getCode(), e.getMessage());
            }
            return Result.error(e.getMessage());
        }
    }
}
