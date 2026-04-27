package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.common.ResultCode;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.AddServiceTypeDTO;
import com.swpu.myopia_management.model.dto.ResearchGroupDTO;
import com.swpu.myopia_management.model.dto.UpdateServiceTypeDTO;
import com.swpu.myopia_management.model.dto.WechatQrcodeDTO;
import com.swpu.myopia_management.model.vo.ResearchGroupVO;
import com.swpu.myopia_management.model.vo.ServiceTypeVO;
import com.swpu.myopia_management.model.vo.WechatQrcodeVO;
import com.swpu.myopia_management.service.GiftService;
import com.swpu.myopia_management.service.ResearchGroupService;
import com.swpu.myopia_management.service.WechatQrcodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 系统参数配置控制器
 * 用于管理研究分组等系统配置
 */
@Slf4j
@RestController
@RequestMapping("/system/config")
@Tag(name = "系统参数配置", description = "系统参数配置管理接口")
public class SystemConfigController {
    
    private final ResearchGroupService researchGroupService;
    private final GiftService giftService;

    private final WechatQrcodeService wechatQrcodeService;
    
    private final FileStorageService fileStorageService;
    
    public SystemConfigController(ResearchGroupService researchGroupService, 
                                   WechatQrcodeService wechatQrcodeService,
                                   FileStorageService fileStorageService,
                                   GiftService giftService) {
            this.giftService = giftService;
            this.researchGroupService = researchGroupService;
        this.wechatQrcodeService = wechatQrcodeService;
        this.fileStorageService = fileStorageService;
    }
    
    /**
     * 获取所有研究分组
     */
    @GetMapping("/research-groups")
    @Operation(summary = "获取所有研究分组", description = "返回所有已配置的研究分组列表")
    public Result<List<ResearchGroupVO>> getResearchGroups() {
        log.info("获取所有研究分组");
        List<ResearchGroupVO> groups = researchGroupService.getAllGroups();
        return Result.success(groups);
    }
    
    /**
     * 分页查询研究分组
     */
    @GetMapping("/research-groups/page")
    @Operation(summary = "分页查询研究分组", description = "分页返回研究分组列表")
    public Result<Page<ResearchGroupVO>> pageResearchGroups(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("分页查询研究分组，pageNum={}, pageSize={}", pageNum, pageSize);
        Page<ResearchGroupVO> page = researchGroupService.pageGroups(pageNum, pageSize);
        return Result.success(page);
    }
    
    /**
     * 创建研究分组
     */
    @PostMapping("/research-groups")
    @Operation(summary = "创建研究分组", description = "添加新的研究分组配置")
    @SaCheckRole(UserType.ADMIN)
    public Result<String> createResearchGroup(
            @Valid @RequestBody ResearchGroupDTO dto) {
        log.info("创建研究分组：{}", dto.getName());
        String id = researchGroupService.createGroup(dto);
        return Result.success(id);
    }
    
    /**
     * 更新研究分组
     */
    @PutMapping("/research-groups")
    @Operation(summary = "更新研究分组", description = "修改已有的研究分组配置")
    @SaCheckRole(UserType.ADMIN)
    public Result<Void> updateResearchGroup(
            @Valid @RequestBody ResearchGroupDTO dto) {
        log.info("更新研究分组：{}", dto.getId());
        researchGroupService.updateGroup(dto);
        return Result.success();
    }
    
    /**
     * 删除研究分组
     */
    @DeleteMapping("/research-groups/{id}")
    @Operation(summary = "删除研究分组", description = "删除指定的研究分组配置")
    @SaCheckRole(UserType.ADMIN)
    public Result<Void> deleteResearchGroup(
            @Parameter(description = "分组 ID") @PathVariable String id) {
        log.info("删除研究分组：{}", id);
        researchGroupService.deleteGroup(id);
        return Result.success();
    }
    
    // ==================== 咨询企微二维码管理接口 ====================
    
    /**
     * 分页查询企微二维码列表（后台管理端）
     */
    @GetMapping("/wechat-qrcodes/page")
    @Operation(summary = "分页查询企微二维码列表", description = "后台管理端使用，支持按区域代码过滤")
    @SaCheckRole(UserType.ADMIN)
    public Result<Page<WechatQrcodeVO>> pageList(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "区域代码（可选）") @RequestParam(required = false) String areaCode) {
        log.info("分页查询企微二维码，pageNum={}, pageSize={}, areaCode={}", pageNum, pageSize, areaCode);
        Page<WechatQrcodeVO> result = wechatQrcodeService.pageList(pageNum, pageSize, areaCode);
        return Result.success(result);
    }
    
    /**
     * 获取所有启用的企微二维码列表（家长端）
     */
    @GetMapping("/wechat-qrcodes/enabled")
    @Operation(summary = "获取所有启用的企微二维码列表", description = "返回所有状态为启用的二维码")
    public Result<List<WechatQrcodeVO>> getEnabledQrcodes() {
        log.info("获取所有启用的企微二维码");
        List<WechatQrcodeVO> result = wechatQrcodeService.getAllEnabled();
        return Result.success(result);
    }
    
    /**
     * 根据区域代码获取二维码（家长端）
     */
    @GetMapping("/wechat-qrcodes/{areaCode}")
    @Operation(summary = "根据区域代码获取二维码", description = "家长端根据区域代码获取对应的咨询企微二维码")
    public Result<WechatQrcodeVO> getByAreaCode(
            @Parameter(description = "区域代码（6 位）", required = true) 
            @PathVariable String areaCode) {
        log.info("根据区域代码获取二维码，areaCode={}", areaCode);
        WechatQrcodeVO result = wechatQrcodeService.getByAreaCode(areaCode);
        if (result == null) {
            return Result.error("该区域暂未配置咨询二维码");
        }
        return Result.success(result);
    }
    
    /**
     * 根据 ID 获取二维码详情（后台管理端）
     */
    @GetMapping("/wechat-qrcodes/detail/{id}")
    @Operation(summary = "根据 ID 获取二维码详情", description = "后台管理端根据 ID 获取二维码详细信息")
    @SaCheckRole(UserType.ADMIN)
    public Result<WechatQrcodeVO> getDetailById(
            @Parameter(description = "二维码 ID", required = true) 
            @PathVariable String id) {
        log.info("根据 ID 获取二维码详情，id={}", id);
        WechatQrcodeVO result = wechatQrcodeService.getById(id);
        if (result == null) {
            return Result.error("二维码不存在");
        }
        return Result.success(result);
    }
    
    /**
     * 上传二维码图片（后台管理端）
     */
    @PostMapping("/wechat-qrcodes/upload")
    @Operation(summary = "上传二维码图片", description = "后台管理端上传企微二维码图片到 OSS，返回 URL")
    @SaCheckRole(UserType.ADMIN)
    public Result<String> uploadQrcode(
            @Parameter(description = "二维码图片文件", required = true) 
            @RequestParam("file") MultipartFile file) {
        log.info("上传企微二维码图片，文件名={}", file.getOriginalFilename());
        
        FileInfo fileInfo = fileStorageService.of(file)
                .setPath("wechat-qrcode/")
                .upload();
        
        log.info("企微二维码图片上传成功，URL={}", fileInfo.getUrl());
        return Result.success(fileInfo.getUrl());
    }
    
    /**
     * 创建企微二维码（后台管理端）
     */
    @PostMapping("/wechat-qrcodes")
    @Operation(summary = "创建企微二维码", description = "后台管理端添加新的咨询企微二维码")
    @SaCheckRole(UserType.ADMIN)
    public Result<String> createQrcode(
            @Valid @RequestBody WechatQrcodeDTO dto) {
        log.info("创建企微二维码，areaCodes={}", dto.getAreaCodes());
        String id = wechatQrcodeService.create(dto);
        return Result.success(id);
    }
    
    /**
     * 更新企微二维码（后台管理端）
     */
    @PutMapping("/wechat-qrcodes")
    @Operation(summary = "更新企微二维码", description = "后台管理端修改已有的咨询企微二维码")
    @SaCheckRole(UserType.ADMIN)
    public Result<Void> updateQrcode(
            @Valid @RequestBody WechatQrcodeDTO dto) {
        log.info("更新企微二维码，id={}", dto.getId());
        wechatQrcodeService.update(dto);
        return Result.success();
    }
    
    /**
     * 删除企微二维码（后台管理端）
     */
    @DeleteMapping("/wechat-qrcodes/{id}")
    @Operation(summary = "删除企微二维码", description = "后台管理端删除指定的咨询企微二维码")
    @SaCheckRole(UserType.ADMIN)
    public Result<Void> deleteQrcode(
            @Parameter(description = "二维码 ID") @PathVariable String id) {
        log.info("删除企微二维码，id={}", id);
        wechatQrcodeService.delete(id);
        return Result.success();
    }

    /**
     * 添加服务类型
     */
    @PostMapping("/service-types")
    @Operation(summary = "添加服务类型", description = "添加新的服务类型")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Long> addServiceType(@RequestBody @Valid AddServiceTypeDTO dto) {
        log.info("添加服务类型，{}", dto);
        Long id = giftService.addGift(dto);
        return Result.success(id);
    }

    /**
     * 分页查询服务类型列表
     */
    @GetMapping("/service-types/page")
    @Operation(summary = "分页查询服务类型列表", description = "获取服务类型分页列表，可按分组ID过滤")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Page<ServiceTypeVO>> pageServiceTypes(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "分组ID（可选）") @RequestParam(required = false) String groupId) {
        log.info("分页查询服务类型列表，pageNum={}, pageSize={}, groupId={}", pageNum, pageSize, groupId);
        Page<ServiceTypeVO> page = giftService.pageServiceTypes(pageNum, pageSize, groupId);
        return Result.success(page);
    }

    /**
     * 根据ID查询服务类型
     */
    @GetMapping("/service-types/{id}")
    @Operation(summary = "根据ID查询服务类型", description = "获取服务类型详情")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<ServiceTypeVO> getServiceTypeById(
            @Parameter(description = "服务类型ID") @PathVariable Long id) {
        log.info("查询服务类型详情，id={}", id);
        ServiceTypeVO vo = giftService.getServiceTypeById(id);
        if (vo == null) {
            return Result.error(ResultCode.NOT_FOUND.getCode(), "服务类型不存在");
        }
        return Result.success(vo);
    }

    /**
     * 修改服务类型
     */
    @PutMapping("/service-types")
    @Operation(summary = "修改服务类型", description = "修改服务类型信息")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> updateServiceType(@RequestBody @Valid UpdateServiceTypeDTO dto) {
        log.info("修改服务类型，{}", dto);
        giftService.updateServiceType(dto);
        return Result.success();
    }

    /**
     * 禁用服务类型
     */
    @PutMapping("/service-types/{id}/disable")
    @Operation(summary = "禁用服务类型", description = "将服务类型状态设为禁用")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> disableServiceType(
            @Parameter(description = "服务类型ID") @PathVariable Long id) {
        log.info("禁用服务类型，id={}", id);
        giftService.updateStatus(id, 0);
        return Result.success();
    }

    /**
     * 启用服务类型
     */
    @PutMapping("/service-types/{id}/enable")
    @Operation(summary = "启用服务类型", description = "将服务类型状态设为启用")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> enableServiceType(
            @Parameter(description = "服务类型ID") @PathVariable Long id) {
        log.info("启用服务类型，id={}", id);
        giftService.updateStatus(id, 1);
        return Result.success();
    }

    /**
     * 删除服务类型
     */
    @DeleteMapping("/service-types/{id}")
    @Operation(summary = "删除服务类型", description = "删除指定服务类型")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> deleteServiceType(
            @Parameter(description = "服务类型ID") @PathVariable Long id) {
        log.info("删除服务类型，id={}", id);
        giftService.deleteServiceType(id);
        return Result.success();
    }

    /**
     * 批量删除服务类型
     */
    @DeleteMapping("/service-types/batch")
    @Operation(summary = "批量删除服务类型", description = "批量删除多个服务类型")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> batchDeleteServiceTypes(
            @Parameter(description = "服务类型ID集合") @RequestBody List<Long> ids) {
        log.info("批量删除服务类型，ids={}", ids);
        giftService.batchDeleteServiceTypes(ids);
        return Result.success();
    }


}
