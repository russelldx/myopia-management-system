package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.MessageSubmitDTO;
import com.swpu.myopia_management.model.vo.MessageVO;
import com.swpu.myopia_management.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * FeedbackController
 * 意见反馈
 * @author russell
 * @date 2026/2/26
 */
@RestController
@RequestMapping("/feedback")
@Slf4j
@Tag(name = "意见反馈相关接口")
public class FeedbackController {
    @Resource
    private MessageService messageService;

    /**
     * 向管理员提交意见反馈（家长/医院端）
     */
    @PostMapping("submit")
    @Operation(summary = "向管理员提交意见反馈", description = "家长或医院提交意见反馈")
    @SaCheckRole(value = {UserType.PARENT,UserType.DOCTOR}, mode = SaMode.OR)
    public Result<Void> submitFeedback(@RequestBody @Valid MessageSubmitDTO dto) {
        log.info("提交意见反馈请求");
        if (dto.getImages().size() > 10) {
            return Result.error("最多只能上传10张图片");
        }
        try {
            messageService.submitFeedbackToAdmin(dto);
            return Result.success();
        } catch (Exception e) {
            log.error("提交意见反馈失败", e);
            return Result.error("提交失败: " + e.getMessage());
        }
    }

    /**
     * 家长向医院提交反馈
     */
    @PostMapping("submit/hospital")
    @Operation(summary = "家长向医院提交反馈", description = "家长向指定医院提交反馈")
    @SaCheckRole(value = {UserType.PARENT})
    public Result<Void> submitFeedbackToHospital(@RequestParam("id") @Parameter(description = "医院id") String hospitalId, @RequestBody @Valid MessageSubmitDTO dto) {
        log.info("提交反馈请求: 医院ID={}", hospitalId);
        if (dto.getImages().size() > 10) {
            return Result.error("最多只能上传10张图片");
        }
        try {
            messageService.submitFeedbackToHospital(hospitalId, dto);
            return Result.success();
        } catch (Exception e) {
            log.error("提交反馈失败", e);
            return Result.error("提交失败: " + e.getMessage());
        }
    }

    /**
     * 反馈图片上传（支持批量上传图片）
     */
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    @Operation(summary = "反馈图片上传", description = "支持批量上传图片，最多10张")
    @SaCheckRole(value = {UserType.PARENT, UserType.DOCTOR}, mode = SaMode.OR)
    public Result<List<String>> uploadFeedbackImages(
            @RequestParam("images")
            @Parameter(description = "可一次上传多张图片，最多10张") MultipartFile[] images) {
        log.info("反馈图片上传请求，图片数量: {}", images.length);
        
        // 校验图片数量
        if (images.length > 10) {
            return Result.error("最多只能上传10张图片");
        }
        
        try {
            List<String> result = messageService.uploadFeedbackImages(Arrays.asList(images)).stream().map(FileInfo::getUrl).toList();
            log.info("反馈图片上传成功: {}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("反馈图片上传失败", e);
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 查询反馈
     */
    @GetMapping("/query")
    @Operation(summary = "查询反馈", description = "管理员、医院查询反馈信息")
    @SaCheckRole(value = {UserType.ADMIN,UserType.DOCTOR, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<List<MessageVO>> queryFeedback() {
        log.info("查询反馈请求");
        try {
            List<MessageVO> list = messageService.queryFeedback();
            log.info("查询反馈成功{}", list);
            return Result.success(list);
        } catch (Exception e){
            log.error("查询反馈失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread/count")
    @Operation(summary = "获取未读反馈数量", description = "获取当前管理员、医生的未读反馈数量, 定时执行")
    @SaCheckRole(value = {UserType.ADMIN,UserType.DOCTOR, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Integer> getUnreadCount() {
        try {
            Integer count = messageService.getUnreadCount();
            return Result.success(count);
        } catch (Exception e) {
            log.error("获取未读反馈数量失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 标记反馈建议已读
     */
    @PutMapping("/read/{id}")
    @Operation(summary = "标记反馈建议已读", description = "将指定反馈建议标记为已读状态")
    @SaCheckRole(value = {UserType.ADMIN,UserType.DOCTOR, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> markAsRead(
            @PathVariable("id") 
            @Parameter(description = "反馈建议ID", required = true) String messageId) {
        try {
            messageService.markAsRead(messageId);
            return Result.success();
        } catch (Exception e) {
            log.error("标记反馈已读失败", e);
            return Result.error("标记失败: " + e.getMessage());
        }
    }

    /**
     * 用户登录时推送未读反馈
     */
    @GetMapping("/push-unread")
    @Operation(summary = "推送未读反馈", description = "管理员、医生登录时调用，推送未读反馈数量和反馈列表")
    @SaCheckRole(value = {UserType.ADMIN,UserType.DOCTOR, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> pushUnreadMessages() {
        try {
            messageService.pushUnreadMessagesOnLogin();
            return Result.success("未读反馈推送完成");
        } catch (Exception e) {
            log.error("推送未读反馈失败", e);
            return Result.error("推送失败: " + e.getMessage());
        }
    }

}
