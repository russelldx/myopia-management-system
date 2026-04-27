package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.WeChatSendByPhonesDTO;
import com.swpu.myopia_management.service.IWeChatNotificationService;
import com.swpu.myopia_management.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 微信服务号消息推送控制器
 * 提供管理员群发消息等功能
 */
@Slf4j
@RestController
@RequestMapping("/wechat")
@Tag(name = "微信服务号消息推送", description = "提供微信服务号消息推送相关接口")
public class WeChatNotificationController {
    
    @Resource
    private IWeChatNotificationService weChatNotificationService;

    @Resource
    private MessageService messageService;

    
    /**
     * 根据手机号列表发送消息
     */
    @PostMapping("/send-by-phones")
    @Operation(summary = "根据手机号列表发送消息", description = "向指定手机号列表的用户发送微信消息")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<Integer> sendByPhones(@Valid @RequestBody WeChatSendByPhonesDTO dto) {
        log.info("发送微信消息请求，phoneList={}, title={}", dto.getPhoneList(), dto.getTitle());
        try {
            // 先发送微信通知
            int successCount = weChatNotificationService.sendNotificationByPhones(
                    dto.getPhoneList(), 
                    dto.getTitle(), 
                    dto.getContent()
            );
            
            // 同步发送站内通知给所有用户
            for (String phone : dto.getPhoneList()) {
                messageService.sendInAppNotification(phone, dto.getTitle(), dto.getContent());
            }
            
            log.info("发送微信消息成功，成功发送数={}", successCount);
            return Result.success(successCount);
        } catch (Exception e) {
            log.error("发送微信消息失败", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }
}
