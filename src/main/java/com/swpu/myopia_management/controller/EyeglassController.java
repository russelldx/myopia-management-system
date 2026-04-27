package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.entity.EyeglassPrescription;
import com.swpu.myopia_management.model.dto.EyeglassRecordDTO;
import com.swpu.myopia_management.model.dto.PrescriptionGenerateDTO;
import com.swpu.myopia_management.model.vo.EyeglassRecordVO;
import com.swpu.myopia_management.model.vo.EyeglassStatisticsVO;
import com.swpu.myopia_management.service.EyeglassPrescriptionService;
import com.swpu.myopia_management.service.EyeglassRecordService;
import com.swpu.myopia_management.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 配镜管理控制器
 * 用于管理患者的配镜记录、眼镜处方、配镜历史等信息
 */
@RestController
@RequestMapping("/eyeglass")
@Slf4j
@Tag(name = "配镜管理", description = "配镜记录、处方管理、配镜历史查询、发送取镜提醒等")
public class EyeglassController {

    @Resource
    private EyeglassRecordService eyeglassRecordService;
    
    @Resource
    private EyeglassPrescriptionService eyeglassPrescriptionService;

    @Resource
    private MessageService messageService;

    /**
     * 获取患者配镜记录列表
     */
    @GetMapping("/records/{patientId}")
    @Operation(summary = "获取患者配镜记录列表", description = "根据患者ID查询配镜历史记录")
    @SaCheckRole(value = {UserType.PARENT, UserType.DOCTOR}, mode = SaMode.OR)
    public Result<List<EyeglassRecordVO>> getEyeglassRecords(
            @Parameter(description = "患者ID") @PathVariable String patientId) {
        try {
            List<EyeglassRecordVO> records = eyeglassRecordService.getEyeglassRecordsByPatientId(patientId);
            return Result.success(records);
        } catch (Exception e) {
            log.error("获取患者配镜记录列表失败，patientId: {}", patientId, e);
            return Result.error("获取配镜记录失败: " + e.getMessage());
        }
    }

    /**
     * 新增配镜记录
     */
    @PostMapping("/record")
    @Operation(summary = "新增配镜记录", description = "为患者添加新的配镜记录")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> addEyeglassRecord(
            @Parameter(description = "配镜记录信息") @RequestBody @Valid EyeglassRecordDTO recordDTO) {
        try {
            String recordId = eyeglassRecordService.createEyeglassRecord(recordDTO);
            Result<String> result = Result.success(recordId);
            result.setMessage("配镜记录创建成功");
            return result;
        } catch (Exception e) {
            log.error("新增配镜记录失败，recordDTO: {}", recordDTO, e);
            return Result.error("新增配镜记录失败: " + e.getMessage());
        }
    }

    /**
     * 更新配镜记录
     */
    @PutMapping("/record/{id}")
    @Operation(summary = "更新配镜记录", description = "更新指定ID的配镜记录")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> updateEyeglassRecord(
            @Parameter(description = "配镜记录ID") @PathVariable String id,
            @Parameter(description = "配镜记录信息") @RequestBody @Valid EyeglassRecordDTO recordDTO) {
        try {
            eyeglassRecordService.updateEyeglassRecord(id, recordDTO);
            return Result.success("配镜记录更新成功");
        } catch (Exception e) {
            log.error("更新配镜记录失败，id: {}, recordDTO: {}", id, recordDTO, e);
            return Result.error("更新配镜记录失败: " + e.getMessage());
        }
    }

    /**
     * 删除配镜记录
     */
    @DeleteMapping("/record/{id}")
    @Operation(summary = "删除配镜记录", description = "删除指定ID的配镜记录")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> deleteEyeglassRecord(
            @Parameter(description = "配镜记录ID") @PathVariable String id) {
        try {
            eyeglassRecordService.deleteEyeglassRecord(id);
            return Result.success("配镜记录删除成功");
        } catch (Exception e) {
            log.error("删除配镜记录失败，id: {}", id, e);
            return Result.error("删除配镜记录失败: " + e.getMessage());
        }
    }

    /**
     * 获取配镜处方详情
     */
    @GetMapping("/prescription/{id}")
    @Operation(summary = "获取配镜处方详情", description = "根据处方ID获取详细的配镜处方信息")
    @SaCheckRole(value = {UserType.PARENT, UserType.DOCTOR}, mode = SaMode.OR)
    public Result<EyeglassPrescription> getPrescriptionDetail(
            @Parameter(description = "处方ID") @PathVariable String id) {
        try {
            EyeglassPrescription prescription = eyeglassPrescriptionService.getById(id);
            if (prescription == null) {
                return Result.error("处方信息不存在");
            }
            return Result.success(prescription);
        } catch (Exception e) {
            log.error("获取处方详情失败，id: {}", id, e);
            return Result.error("获取处方详情失败: " + e.getMessage());
        }
    }

    /**
     * 生成配镜处方
     */
    @PostMapping("/prescription/generate")
    @Operation(summary = "生成配镜处方", description = "根据检查结果自动生成配镜处方")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> generatePrescription(
            @Parameter(description = "处方生成信息") @RequestBody @Valid PrescriptionGenerateDTO generateDTO) {
        try {
            String prescriptionId = eyeglassPrescriptionService.generatePrescription(generateDTO);
            Result<String> result = Result.success(prescriptionId);
            result.setMessage("处方生成成功");
            return result;
        } catch (Exception e) {
            log.error("生成配镜处方失败，generateDTO: {}", generateDTO, e);
            return Result.error("生成配镜处方失败: " + e.getMessage());
        }
    }

    /**
     * 获取患者当前佩戴的眼镜信息
     */
    @GetMapping("/current/{patientId}")
    @Operation(summary = "获取当前佩戴眼镜", description = "获取患者当前正在使用的眼镜信息")
    @SaCheckRole(value = {UserType.PARENT})
    public Result<EyeglassRecordVO> getCurrentEyeglass(
            @Parameter(description = "患者ID") @PathVariable String patientId) {
        try {
            EyeglassRecordVO currentEyeglass = eyeglassRecordService.getCurrentEyeglass(patientId);
            return Result.success(currentEyeglass);
        } catch (Exception e) {
            log.error("获取当前佩戴眼镜信息失败，patientId: {}", patientId, e);
            return Result.error("获取当前眼镜信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取配镜统计信息
     */
    @GetMapping("/statistics/{patientId}")
    @Operation(summary = "获取配镜统计", description = "获取患者的配镜次数、更换频率等统计信息")
    @SaCheckRole(value = {UserType.PARENT, UserType.DOCTOR}, mode = SaMode.OR)
    public Result<EyeglassStatisticsVO> getEyeglassStatistics(
            @Parameter(description = "患者ID") @PathVariable String patientId) {
        try {
            EyeglassStatisticsVO statistics = eyeglassRecordService.getEyeglassStatistics(patientId);
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取配镜统计信息失败，patientId: {}", patientId, e);
            return Result.error("获取配镜统计失败: " + e.getMessage());
        }
    }

    /**
     * 导出配镜记录
     */
    @GetMapping("/export/{patientId}")
    @Operation(summary = "导出配镜记录", description = "导出患者的所有配镜记录为Excel文件")
    @SaCheckRole(value = {UserType.DOCTOR})
    public void exportEyeglassRecords(
            @Parameter(description = "患者ID") @PathVariable String patientId,
            HttpServletResponse response) {
        try {
            List<EyeglassRecordVO> records = eyeglassRecordService.getEyeglassRecordsByPatientId(patientId);
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("配镜记录_" + patientId, StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName + ".xlsx");
            
            // 导出Excel文件
            eyeglassRecordService.exportEyeglassRecords(records, response.getOutputStream());
            
            log.info("配镜记录导出成功，patientId: {}", patientId);
        } catch (Exception e) {
            log.error("导出配镜记录失败，patientId: {}", patientId, e);
            try {
                response.setContentType("text/plain;charset=utf-8");
                PrintWriter writer = response.getWriter();
                writer.write("导出失败: " + e.getMessage());
                writer.flush();
            } catch (Exception ex) {
                log.error("写入错误信息失败", ex);
            }
        }
    }

    /**
     * 发送取镜提醒
     */
    @GetMapping("/remind")
    @Operation(summary = "发送取镜提醒", description = "发送取镜提醒给指定患者")
    @SaCheckRole(value = {UserType.DOCTOR})
    public Result<String> sendPickUpRemind(
            @Parameter(description = "患者 ID") @RequestParam String patientId) {
        try {
            messageService.sendPickUpRemind(patientId);
            return Result.success("取镜提醒已发送");
        } catch (Exception e) {
            log.error("发送取镜提醒失败，patientId: {}", patientId, e);
            return Result.error("发送取镜提醒失败：" + e.getMessage());
        }
    }

    /**
     * 确认取镜
     */
    @PutMapping("/confirm-pickup/{patientId}")
    @Operation(summary = "确认取镜", description = "确认患者已取镜，将患者的 isGlasses 字段设置为 0")
    @SaCheckRole(UserType.DOCTOR)
    public Result<String> confirmPickUp(
            @Parameter(description = "患者 ID") @PathVariable String patientId) {
        try {
            eyeglassRecordService.confirmPickUp(patientId);
            return Result.success("确认取镜成功");
        } catch (Exception e) {
            log.error("确认取镜失败，patientId: {}", patientId, e);
            return Result.error("确认取镜失败：" + e.getMessage());
        }
    }
}