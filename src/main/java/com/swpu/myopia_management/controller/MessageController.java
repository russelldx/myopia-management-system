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
 * MessageController
 * 消息通知
 * @author russell
 * @date 2026/2/26
 */
@Slf4j
@RestController
@RequestMapping("/message")
@Tag(name = "消息通知相关接口")
public class MessageController {
    @Resource
    private MessageService messageService;

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread/count")
    @Operation(summary = "获取未读消息数量", description = "获取当前用户的未读消息数量, 定时执行")
    public Result<Integer> getUnreadCount() {
        try {
            Integer count = messageService.getUnreadCount();
            return Result.success(count);
        } catch (Exception e) {
            log.error("获取未读消息数失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 标记消息已读
     */
    @PutMapping("/read/{id}")
    @Operation(summary = "标记消息已读", description = "将指定消息标记为已读状态")
    public Result<Void> markAsRead(
            @PathVariable("id")
            @Parameter(description = "消息ID", required = true) String messageId) {
        try {
            messageService.markAsRead(messageId);
            return Result.success();
        } catch (Exception e) {
            log.error("标记消息已读失败", e);
            return Result.error("标记失败: " + e.getMessage());
        }
    }

    /**
     * 用户登录时推送未读消息
     */
    @GetMapping("/push-unread")
    @Operation(summary = "推送未读消息数", description = "用户登录时调用，推送未读消息数和消息列表")
    public Result<String> pushUnreadMessages() {
        try {
            messageService.pushUnreadMessagesOnLogin();
            return Result.success("未读消息推送完成");
        } catch (Exception e) {
            log.error("推送未读消息失败", e);
            return Result.error("推送失败: " + e.getMessage());
        }
    }

    /**
     * 家长端查看消息
     */
    @GetMapping("/query")
    @Operation(summary = "家长端查看消息")
    @SaCheckRole(UserType.PARENT)
    public Result<List<MessageVO>> getMessagesForParent() {
        try {
            List<MessageVO> messages = messageService.getMessagesForParent();
            log.info("查看消息成功{}", messages);
            return Result.success(messages);
        } catch (Exception e) {
            log.error("查看所有消息失败", e);
            return Result.error("查看失败: " + e.getMessage());
        }
    }

    /**
     * 管理员发送通知
     */
    @PostMapping("/admin/send-notification")
    @Operation(summary = "管理员发送通知", description = "异步发送通知给指定区域的所有用户，可精确到省、市。区域管理员仅能向其管理的区域发送通知")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> sendNotification(@RequestBody @Valid MessageSubmitDTO messageSubmitDTO) {
        try {
            log.info("管理员异步发送通知{}", messageSubmitDTO);
            messageService.sendToAreaUsers(messageSubmitDTO);
            return Result.success();
        } catch (Exception e) {
            log.error("发送通知失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 一键消息已读
     */
    @PutMapping("/mark-all-read")
    @Operation(summary = "一键消息已读", description = "将所有消息标记为已读状态，并清理未读数")
    public Result<Void> markAllAsReadForParent() {
        try {
            messageService.markAllAsReadForParent();
            return Result.success();
        } catch (Exception e) {
            log.error("标记所有消息已读失败", e);
            return Result.error("标记失败：" + e.getMessage());
        }
    }

    /**
     * 通知图片上传（支持批量上传图片）
     */
    @PostMapping(value = "/upload-notification-image", consumes = "multipart/form-data")
    @Operation(summary = "通知图片上传", description = "支持批量上传图片，最多 10 张，用于管理员发送通知时附件图片")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<List<String>> uploadNotificationImages(
            @RequestParam("images")
            @Parameter(description = "可一次上传多张图片，最多 10 张") MultipartFile[] images) {
        log.info("通知图片上传请求，图片数量：{}", images.length);
        
        // 校验图片数量
        if (images.length > 10) {
            return Result.error("最多只能上传 10 张图片");
        }
        
        try {
            List<String> result = messageService.uploadNotificationImages(Arrays.asList(images)).stream().map(FileInfo::getUrl).toList();
            log.info("通知图片上传成功：{}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("通知图片上传失败", e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }

}
