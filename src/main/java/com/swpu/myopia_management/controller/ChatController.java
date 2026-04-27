package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.SendChatDTO;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.vo.ChatRecordVO;
import com.swpu.myopia_management.service.ChatRecordService;
import com.swpu.myopia_management.util.SessionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * ChatController
 * 聊天控制器
 * @author russell
 * @date 2026/3/25
 */
@RestController
//@RequestMapping("/chat")
@Slf4j
@Tag(name = "家长、管理员聊天", description = "家长与管理员聊天相关接口")
@Validated
public class ChatController {
    @Resource
    private ChatRecordService chatRecordService;

    /**
     * 发送聊天信息（WebSocket STOMP）
     * @param sendChatDTO 发送消息的DTO
     * @param principal WebSocket 连接时验证的用户身份
     */
    @MessageMapping("/chat.send")
    public void sendChatMessage(SendChatDTO sendChatDTO, Principal principal) {
        String senderPhone = principal.getName();
        log.info("发送消息: {}, 发送者: {}", sendChatDTO, senderPhone);
        chatRecordService.sendChatMessage(sendChatDTO, senderPhone);
    }


    // ==================== REST 接口 ====================

    /**
     * 获取聊天历史记录
     */
    @GetMapping("/history")
    @Operation(summary = "获取聊天历史记录", description = "家长端不传otherPhone，管理员端传家长手机号")
    @SaCheckRole(value = {UserType.PARENT, UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<List<ChatRecordVO>> getChatHistory(
            @RequestParam(required = false) @Parameter(description = "对方手机号（家长端不传，管理员端传家长手机号）") String otherPhone,
            @RequestParam(defaultValue = "50") @Parameter(description = "限制条数") Integer limit) {
        String currentPhone = StpUtil.getLoginIdAsString();
        List<ChatRecordVO> history = chatRecordService.getChatHistory(currentPhone, otherPhone, limit);
        return Result.success(history);
    }

    /**
     * 获取未读消息数
     */
    @GetMapping("/unread/count")
    @Operation(summary = "获取未读消息数", description = "家长获取总未读数；管理员获取所有家长发送的未读消息总数")
    @SaCheckRole(value = {UserType.PARENT, UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Integer> getUnreadCount() {
        String phone = StpUtil.getLoginIdAsString();
        String userType;
        try {
            userType = ((User) SessionUtil.getUserInfo()).getRole();
        } catch (NullPointerException e) {
            return Result.error("获取用户角色失败");
        }
        return Result.success(chatRecordService.getUnreadCount(phone, userType));
    }

    /**
     * 获取单个家长的未读消息数（管理员使用）
     */
    @GetMapping("/unread/count/parent")
    @Operation(summary = "获取单个家长未读数", description = "管理员获取指定家长发送的未读消息数")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Integer> getUnreadCountByParent(
            @RequestParam @Parameter(description = "家长手机号", required = true) String parentPhone) {
        return Result.success(chatRecordService.getUnreadCountByParentPhone(parentPhone));
    }

    /**
     * 标记消息已读
     */
    @PutMapping("/read/{recordId}")
    @Operation(summary = "标记消息已读", description = "标记消息已读")
    @SaCheckRole(value = {UserType.PARENT, UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> markAsRead(@PathVariable @Parameter(description = "聊天记录id", required = true) String recordId) {
        try {
            chatRecordService.markAsRead(recordId);
        } catch (NullPointerException e) {
            return Result.error("获取用户角色失败");
        }
        return Result.success();
    }

    /**
     * 标记与某人的所有消息已读
     */
    @PutMapping("/read/all")
    @Operation(summary = "标记与某人所有消息已读", description = "家长端不用传参，标记管理员发送的消息为已读；管理员端传家长手机号，标记该家长发送的消息为已读")
    @SaCheckRole(value = {UserType.PARENT, UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Void> markAllAsRead(
            @RequestParam(required = false) @Parameter(description = "对方手机号（家长端不传，管理员端传家长手机号）") String otherPhone) {
        try {
            chatRecordService.markAllAsRead(otherPhone);
        } catch (NullPointerException e) {
            return Result.error("获取用户角色失败");
        }
        return Result.success();
    }
}
