package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.ExpertBatchDeleteDTO;
import com.swpu.myopia_management.model.dto.ExpertCreateDTO;
import com.swpu.myopia_management.model.dto.ExpertQueryDTO;
import com.swpu.myopia_management.model.dto.ExpertUpdateDTO;
import com.swpu.myopia_management.model.vo.ExpertVO;
import com.swpu.myopia_management.service.ExpertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 专家风采控制器
 */
@RestController
@RequestMapping("/expert")
@Tag(name = "专家风采管理", description = "专家风采相关接口")
@Slf4j
public class ExpertController {

    @Autowired
    private ExpertService expertService;

    @PostMapping("")
    @Operation(summary = "创建专家风采", description = "创建新的专家风采记录")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> createExpert(@RequestBody @Valid ExpertCreateDTO createDTO) {
        try {
            String expertId = expertService.createExpert(createDTO);
            return Result.success(expertId);
        } catch (Exception e) {
            log.error("创建专家风采失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("")
    @Operation(summary = "更新专家风采", description = "更新已有的专家风采记录")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> updateExpert(@RequestBody @Valid ExpertUpdateDTO updateDTO) {
        try {
            String result = expertService.updateExpert(updateDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新专家风采失败", e);
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{expertId}")
    @Operation(summary = "删除专家风采", description = "删除指定的专家风采记录")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> deleteExpert(
            @Parameter(description = "专家 ID") @PathVariable String expertId) {
        try {
            String result = expertService.deleteExpert(expertId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("删除专家风采失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除专家风采", description = "批量删除指定的专家风采记录")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> batchDeleteExperts(@RequestBody @Valid ExpertBatchDeleteDTO dto) {
        log.info("批量删除专家请求：ids={}", dto.getIds());
        try {
            String result = expertService.batchDeleteExperts(dto.getIds());
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量删除专家风采失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/page")
    @Operation(summary = "分页查询专家风采", description = "分页查询专家风采列表，支持按姓名、职称、区域等条件查询")
    public Result<IPage<ExpertVO>> getExpertPage(@RequestBody ExpertQueryDTO queryDTO) {
        try {
            IPage<ExpertVO> pageResult = expertService.getExpertPage(queryDTO);
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("查询专家风采列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{expertId}")
    @Operation(summary = "获取专家详情", description = "根据 ID 获取专家风采详情")
    public Result<ExpertVO> getExpertById(
            @Parameter(description = "专家 ID") @PathVariable String expertId) {
        try {
            ExpertVO expertVO = expertService.getExpertById(expertId);
            return Result.success(expertVO);
        } catch (Exception e) {
            log.error("获取专家详情失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传图片
     */
    @PostMapping("/image/{Id}")
    @Operation(summary = "上传图片", description = "上传图片")
    public Result<String> uploadImage(@RequestParam("image") @RequestBody MultipartFile image,@PathVariable String Id) {
        try {
            FileInfo fileInfo = expertService.uploadImageForExpert(image, Id);
            log.info("图片上传成功: {}", fileInfo);
            return Result.success(fileInfo.getUrl());
        } catch (Exception e) {
            log.error("图片上传失败", e);
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
