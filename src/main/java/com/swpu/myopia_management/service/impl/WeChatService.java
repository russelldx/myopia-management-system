package com.swpu.myopia_management.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swpu.myopia_management.config.WeChatConfig;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.dto.WeChatUserInfoDTO;
import com.swpu.myopia_management.service.IWeChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatService implements IWeChatService {
    
    private final WeChatConfig weChatConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 通过微信授权码获取用户信息
     * @param code 微信授权码
     * @return 微信用户信息
     */
    @Override
    public WeChatUserInfoDTO getWeChatUserInfo(String code) {
        try {
            // 构建请求参数
            Map<String, String> params = new HashMap<>();
            params.put("appid", weChatConfig.getAppId());
            params.put("secret", weChatConfig.getAppSecret());
            params.put("js_code", code);
            params.put("grant_type", "authorization_code");
            
            // 发送HTTP请求
            RestTemplate restTemplate = new RestTemplate();
            StringBuilder url = new StringBuilder(weChatConfig.getApiUrl());
            url.append("?appid=").append(params.get("appid"))
               .append("&secret=").append(params.get("secret"))
               .append("&js_code=").append(params.get("js_code"))
               .append("&grant_type=").append(params.get("grant_type"));
            
            ResponseEntity<String> response = restTemplate.getForEntity(url.toString(), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();
                log.debug("微信API响应: {}", responseBody);
                
                // 解析响应
                Map<String, Object> resultMap = objectMapper.readValue(responseBody, Map.class);
                
                // 检查是否有错误
                if (resultMap.containsKey("errcode")) {
                    Integer errCode = (Integer) resultMap.get("errcode");
                    String errMsg = (String) resultMap.get("errmsg");
                    log.error("微信API调用失败: errcode={}, errmsg={}", errCode, errMsg);
                    throw new BusinessException("微信登录失败: " + errMsg);
                }
                
                // 构造用户信息
                WeChatUserInfoDTO userInfo = new WeChatUserInfoDTO();
                userInfo.setOpenId((String) resultMap.get("openid"));
                userInfo.setUnionId((String) resultMap.get("unionid"));
                
                // 微信API不会直接返回性别信息，这里设置默认值
                userInfo.setGender(0);
                
                log.info("成功获取微信用户信息: openId={}", userInfo.getOpenId());
                return userInfo;
            } else {
                log.error("微信API调用失败，HTTP状态码: {}", response.getStatusCode());
                throw new BusinessException("微信登录失败");
            }
            
        } catch (Exception e) {
            log.error("调用微信 API 异常", e);
            throw new BusinessException("微信登录失败：" + e.getMessage());
        }
    }
        
    /**
     * 通过手机号 code 获取微信用户手机号
     * @param phoneCode 获取手机号的 code（前端从微信 getPhoneNumber 按钮获取）
     * @return 手机号
     */
    @Override
    public String getWeChatPhoneNumber(String phoneCode) {
        try {
            // 先获取 access_token
            String accessToken = getAccessToken();
                
            // 构建请求体
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("code", phoneCode);
                
            // 发送 POST 请求
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;
                
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
                
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
                
            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();
                log.debug("获取手机号微信 API 响应：{}", responseBody);
                    
                // 解析响应
                Map<String, Object> resultMap = objectMapper.readValue(responseBody, Map.class);
                    
                // 检查是否有错误
                if (resultMap.containsKey("errcode")) {
                    Integer errCode = (Integer) resultMap.get("errcode");
                    String errMsg = (String) resultMap.get("errmsg");
                    if (errCode == 0 && resultMap.containsKey("phone_info")) {
                        Map<String, Object> phoneInfo = (Map<String, Object>) resultMap.get("phone_info");
                        String phoneNumber = (String) phoneInfo.get("phoneNumber");
                        log.info("成功获取微信用户手机号：{}", phoneNumber);
                        return phoneNumber;
                    } else {
                        log.error("获取手机号失败：errcode={}, errmsg={}", errCode, errMsg);
                        return null;
                    }
                }
            } else {
                log.error("获取手机号失败，HTTP 状态码：{}", response.getStatusCode());
            }
                
        } catch (Exception e) {
            log.error("获取微信手机号异常", e);
        }
            
        return null;
    }
        
    /**
     * 获取微信全局接口调用凭证 access_token
     * @return access_token
     */
    private String getAccessToken() {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + 
                        weChatConfig.getAppId() + "&secret=" + weChatConfig.getAppSecret();
                
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
                
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> resultMap = objectMapper.readValue(response.getBody(), Map.class);
                String accessToken = (String) resultMap.get("access_token");
                log.debug("成功获取 access_token");
                return accessToken;
            }
        } catch (Exception e) {
            log.error("获取 access_token 异常", e);
        }
        return null;
    }
}
