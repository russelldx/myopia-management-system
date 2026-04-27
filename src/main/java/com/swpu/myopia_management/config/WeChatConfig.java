package com.swpu.myopia_management.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "wechat")
public class WeChatConfig {
    
    /**
     * 微信小程序 AppID（与服务号共用）
     */
    private String appId = "";
    
    /**
     * 微信小程序 AppSecret（与服务号共用）
     */
    private String appSecret = "";
    
    /**
     * 微信 API 基础 URL
     */
    private String apiUrl = "https://api.weixin.qq.com/sns/jscode2session";
    
    /**
     * 通用模板消息 ID（进组通知、管理员群发均使用此模板）
     */
    private String templateId = "";
    
    /**
     * 预约成功通知专用模板 ID
     */
    private String reservationTemplateId = "";
    
    /**
     * 消息跳转链接（点击模板消息跳转的H5页面地址）
     */
    private String messageJumpUrl = "";
    
    /**
     * 是否启用微信服务号推送（默认启用）
     */
    private Boolean enableOfficialPush = true;
}
