package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.InstitutionBatchDeleteDTO;
import com.swpu.myopia_management.model.dto.InstitutionDTO;
import com.swpu.myopia_management.model.dto.InstitutionPageQueryDTO;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.vo.AdminUserVO;
import com.swpu.myopia_management.model.vo.BaseUserVO;
import com.swpu.myopia_management.model.vo.InstitutionPageVO;
import com.swpu.myopia_management.service.InstitutionService;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.InstitutionPrefix;
import com.swpu.myopia_management.service.UserService;
import com.swpu.myopia_management.util.SessionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 机构管理控制器
 *
 */
@Slf4j
@RestController
@RequestMapping("/institutions")
@RequiredArgsConstructor
@Tag(name = "机构管理", description = "机构信息的增删查改接口")
public class InstitutionController {

    private final InstitutionService institutionService;
    
    private final RedisService redisService;
    private final UserService userService;

    /**
     * 分页查询机构列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询机构", description = "分页查询机构列表，支持按名称、类型等条件筛选")
    public Result<IPage<InstitutionPageVO>> getInstitutionPage(@Valid InstitutionPageQueryDTO queryDTO) {
        log.info("分页查询机构请求：pageNum={}, pageSize={}, name={}, type={}",
                queryDTO.getPageNum(), queryDTO.getPageSize(), queryDTO.getName(), queryDTO.getType());
        try {
            // 如果是区域管理员，自动设置其管理区域代码
            if (StpUtil.hasRole(UserType.AREA_ADMIN)) {
                AdminUserVO adminUser = (AdminUserVO) SessionUtil.getUserDetail();
                queryDTO.setAreaCode(adminUser.getManageAreaCode());
                log.info("区域管理员查询，自动设置区域代码：{}", adminUser.getManageAreaCode());
            }
                
            IPage<InstitutionPageVO> result = institutionService.getInstitutionPage(queryDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("分页查询机构失败", e);
            return Result.error("分页查询机构失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取机构详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取机构详情", description = "根据机构ID获取机构详细信息")
    public Result<Institution> getInstitutionById(
            @Parameter(description = "机构ID", required = true) @PathVariable String id) {
        log.info("获取机构详情请求: id={}", id);
        try {
            // 先尝试从缓存获取
            Institution cachedResult = redisService.get(InstitutionPrefix.INSTITUTION_DETAIL, id, Institution.class);
            if (cachedResult != null) {
                log.info("从缓存中获取机构详情：{}", id);
                return Result.success(cachedResult);
            }
            
            Institution institution = institutionService.getById(id);
            if (institution == null) {
                return Result.error("机构不存在");
            }
            
            // 存入缓存
            redisService.set(InstitutionPrefix.INSTITUTION_DETAIL, id, institution);
            log.info("机构详情已存入缓存：{}", id);
            
            return Result.success(institution);
        } catch (Exception e) {
            log.error("获取机构详情失败", e);
            return Result.error("获取机构详情失败: " + e.getMessage());
        }
    }

    /**
     * 添加新机构
     */
    @PostMapping
    @Operation(summary = "添加机构", description = "添加新的机构信息")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> addInstitution(@RequestBody @Valid InstitutionDTO institutionDTO) {
        log.info("添加机构请求: name={}, type={}", institutionDTO.getName(), institutionDTO.getType());
        try {
            String result = institutionService.addInstitution(institutionDTO);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("添加机构失败", e);
            return Result.error("添加机构失败: " + e.getMessage());
        }
    }

    /**
     * 更新机构信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新机构", description = "更新机构信息")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> updateInstitution(
            @Parameter(description = "机构ID", required = true) @PathVariable String id,
            @RequestBody @Valid InstitutionDTO institutionDTO) {
        log.info("更新机构请求: id={}, name={}", id, institutionDTO.getName());
        try {
            institutionDTO.setId(id);
            String result = institutionService.updateInstitution(institutionDTO);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("更新机构失败", e);
            return Result.error("更新机构失败: " + e.getMessage());
        }
    }

    /**
     * 删除机构
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除机构", description = "删除指定ID的机构")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> deleteInstitution(
            @Parameter(description = "机构ID", required = true) @PathVariable String id) {
        log.info("删除机构请求: id={}", id);
        try {
            String result = institutionService.deleteInstitution(id);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("删除机构失败", e);
            return Result.error("删除机构失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除机构
     */
    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除机构", description = "批量删除指定ID列表的机构")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> batchDeleteInstitutions(@RequestBody @Valid InstitutionBatchDeleteDTO dto) {
        log.info("批量删除机构请求: ids={}", dto.getIds());
        try {
            String result = institutionService.batchDeleteInstitutions(dto.getIds());
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("批量删除机构失败", e);
            return Result.error("批量删除机构失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有机构（下拉选择用）
     */
    @GetMapping("/all")
    @Operation(summary = "获取所有机构", description = "获取所有有效的机构列表，用于下拉选择")
    public Result<IPage<Institution>> getAllInstitutions(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "100") @RequestParam(defaultValue = "100") Integer pageSize) {
        log.info("获取所有机构请求: pageNum={}, pageSize={}", pageNum, pageSize);

        try {
            String areaCode = null;
            User userinfo = (User) SessionUtil.getUserInfo();
            if(userinfo ==  null){
                userinfo = userService.getUserInfo();
            }
            if(userinfo.getRole().equals(UserType.PARENT)&&userinfo.getAreaCode()!=null){
                areaCode = userinfo.getAreaCode();
            }
            IPage<Institution> result = institutionService.getAllInstitutionsPage(pageNum, pageSize, areaCode);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取所有机构失败", e);
            return Result.error("获取所有机构失败: " + e.getMessage());
        }
    }
}