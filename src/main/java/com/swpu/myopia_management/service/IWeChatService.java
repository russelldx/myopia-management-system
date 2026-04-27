package com.swpu.myopia_management.service;

import com.swpu.myopia_management.model.dto.WeChatUserInfoDTO;

/**
 * 微信服务接口
 * 提供微信小程序登录、用户信息获取等功能
 */
public interface IWeChatService {
    
    /**
     * 通过微信授权码获取用户信息
     * @param code 微信授权码
     * @return 微信用户信息
     */
    WeChatUserInfoDTO getWeChatUserInfo(String code);
    
    /**
     * 通过手机号 code 获取微信用户手机号
     * @param phoneCode 获取手机号的 code（前端从微信 getPhoneNumber 按钮获取）
     * @return 手机号
     */
    String getWeChatPhoneNumber(String phoneCode);
}
