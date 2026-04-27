package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.NumberSourceAddRequestDTO;
import com.swpu.myopia_management.model.dto.NumberSourceBatchDeleteDTO;
import com.swpu.myopia_management.model.dto.NumberSourceDeleteDTO;
import com.swpu.myopia_management.model.dto.NumberSourceListRequestDTO;
import com.swpu.myopia_management.model.vo.NumberSourceVO;
import com.swpu.myopia_management.service.NumberSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * NumberSourceController
 * 医院号源
 * @author russell
 * @date 2026/1/28
 */
@RestController
@RequestMapping("/hospital/numberSource")
@Tag(name = "医院号源管理", description = "医院号源接口")
@Validated
@Slf4j
public class NumberSourceController {

    @Resource
    private NumberSourceService numberSourceService;

    /**
     * 生成号源
     * @param numberSourceAddRequestDTO 号源添加请求DTO
     * @return 添加结果
     */
    @PostMapping("/add")
    @Operation(summary = "生成(修改)号源", description = "医院添加号源，如果号源已存在且无人预约则修改号源")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> addNumberSource(@RequestBody @Valid NumberSourceAddRequestDTO numberSourceAddRequestDTO) {
        log.info("医院添加号源：{}", numberSourceAddRequestDTO);
        try {
            numberSourceService.addNumberSource(numberSourceAddRequestDTO);
            return Result.success("号源添加成功");
        } catch (BusinessException e) {
            log.error("号源添加失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除号源
     */
    @PostMapping("/delete")
    @Operation(summary = "删除号源", description = "医院删除号源")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> deleteNumberSource(@RequestBody @Valid NumberSourceDeleteDTO numberSourceDeleteDTO) {
        log.info("删除号源：{}", numberSourceDeleteDTO);
        try {
            numberSourceService.deleteNumberSource(numberSourceDeleteDTO);
            return Result.success("号源删除成功");
        } catch (BusinessException e) {
            log.error("号源删除失败：{}", e.getMessage());
            return Result.error(e.getCode(), e.getMessage());
        }
    }

    /**
     * 批量删除号源
     */
    @PostMapping("/deleteBatch")
    @Operation(summary = "批量删除号源", description = "根据号源ID批量删除")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> deleteBatchByIds(@RequestBody @Valid NumberSourceBatchDeleteDTO batchDeleteDTO) {
        log.info("批量删除号源：{}", batchDeleteDTO);
        try {
            numberSourceService.deleteBatchByIds(batchDeleteDTO);
            return Result.success("批量删除号源成功");
        } catch (BusinessException e) {
            log.error("批量删除号源失败：{}", e.getMessage());
            return Result.error(e.getCode(), e.getMessage());
        }
    }



    /**
     * 医生端查询号源列表
     * @param numberSourceListRequestDTO 号源查询请求DTO
     * @return 号源列表
     */
    @PostMapping("/list")
    @Operation(summary = "医生端查询号源列表", description = "医院查询号源列表")
    @SaCheckRole(UserType.DOCTOR)
    public Result<List<NumberSourceVO>> list(@RequestBody @Valid NumberSourceListRequestDTO numberSourceListRequestDTO) {
        log.info("查询号源列表：{}", numberSourceListRequestDTO);
        List<NumberSourceVO> list = numberSourceService.list(numberSourceListRequestDTO);
        return Result.success(list);
    }
}
