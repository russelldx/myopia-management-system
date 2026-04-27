package com.swpu.myopia_management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swpu.myopia_management.config.WeChatConfig;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.service.IWeChatOfficialAccountService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 微信服务号消息推送服务实现类
 * 提供模板消息推送、订阅消息推送等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatOfficialAccountService implements IWeChatOfficialAccountService {
    
    private final WeChatConfig weChatConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Access Token 缓存（生产环境建议使用 Redis）
     * key: "official_account", value: AccessTokenInfo
     */
    private static final Map<String, AccessTokenInfo> TOKEN_CACHE = new ConcurrentHashMap<>();
    
    /**
     * Access Token 有效期（秒），提前 5 分钟刷新
     */
    private static final int TOKEN_EXPIRE_BUFFER = 300;
    
    /**
     * Access Token 信息
     */
    @Data
    private static class AccessTokenInfo {
        private String accessToken;
        private long expireTime;
        
        public boolean isExpired() {
            return System.currentTimeMillis() >= expireTime;
        }
    }
    
    /**
     * 获取微信服务号 Access Token（带缓存）
     * @return access_token
     */
    @Override
    public String getAccessToken() {
        String cacheKey = "official_account";
        AccessTokenInfo cachedToken = TOKEN_CACHE.get(cacheKey);
        
        // 检查缓存是否有效
        if (cachedToken != null && !cachedToken.isExpired()) {
            log.debug("使用缓存的 access_token");
            return cachedToken.getAccessToken();
        }
        
        // 从微信服务器获取新的 access_token
        try {
            RestTemplate restTemplate = new RestTemplate();
            // 使用统一的 AppID 和 AppSecret
            String url = String.format(
                "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
                weChatConfig.getAppId(),
                weChatConfig.getAppSecret()
            );
            
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> resultMap = objectMapper.readValue(response.getBody(), Map.class);
                
                if (resultMap.containsKey("errcode")) {
                    Integer errCode = (Integer) resultMap.get("errcode");
                    String errMsg = (String) resultMap.get("errmsg");
                    log.error("获取 access_token 失败: errcode={}, errmsg={}", errCode, errMsg);
                    throw new BusinessException("获取微信 access_token 失败: " + errMsg);
                }
                
                String accessToken = (String) resultMap.get("access_token");
                Integer expiresIn = (Integer) resultMap.get("expires_in");
                
                // 缓存 token，提前 5 分钟过期
                AccessTokenInfo tokenInfo = new AccessTokenInfo();
                tokenInfo.setAccessToken(accessToken);
                tokenInfo.setExpireTime(System.currentTimeMillis() + (expiresIn - TOKEN_EXPIRE_BUFFER) * 1000L);
                TOKEN_CACHE.put(cacheKey, tokenInfo);
                
                log.info("成功获取并缓存 access_token，有效期: {} 秒", expiresIn);
                return accessToken;
            } else {
                log.error("获取 access_token 失败，HTTP 状态码: {}", response.getStatusCode());
                throw new BusinessException("获取微信 access_token 失败");
            }
        } catch (Exception e) {
            log.error("获取 access_token 异常", e);
            throw new BusinessException("获取微信 access_token 异常: " + e.getMessage());
        }
    }
    
    /**
     * 发送模板消息
     * @param openId 接收者 openid
     * @param templateId 模板 ID
     * @param url 点击消息跳转的 URL（可为空）
     * @param data 模板数据
     * @return 消息 ID
     */
    @Override
    public String sendTemplateMessage(String openId, String templateId, String url, 
                                      Map<String, TemplateDataItem> data) {
        if (StrUtil.isBlank(openId)) {
            throw new BusinessException("openid 不能为空");
        }
        if (StrUtil.isBlank(templateId)) {
            throw new BusinessException("模板 ID 不能为空");
        }
        if (data == null || data.isEmpty()) {
            throw new BusinessException("模板数据不能为空");
        }
        
        try {
            String accessToken = getAccessToken();
            String apiUrl = "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=" + accessToken;
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("touser", openId);
            requestBody.put("template_id", templateId);
            requestBody.put("url", StrUtil.isNotBlank(url) ? url : "");
            requestBody.put("data", data);
            
            // 发送 POST 请求
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> resultMap = objectMapper.readValue(response.getBody(), Map.class);
                Integer errCode = (Integer) resultMap.get("errcode");
                
                if (errCode == 0) {
                    String msgId = String.valueOf(resultMap.get("msgid"));
                    log.info("模板消息发送成功，openid={}, msgid={}", openId, msgId);
                    return msgId;
                } else {
                    String errMsg = (String) resultMap.get("errmsg");
                    log.error("模板消息发送失败: errcode={}, errmsg={}, openid={}", errCode, errMsg, openId);
                    throw new BusinessException("模板消息发送失败: " + errMsg);
                }
            } else {
                log.error("模板消息发送失败，HTTP 状态码: {}", response.getStatusCode());
                throw new BusinessException("模板消息发送失败");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("发送模板消息异常，openid={}", openId, e);
            throw new BusinessException("发送模板消息异常: " + e.getMessage());
        }
    }
    
    /**
     * 批量发送模板消息
     * @param openIds 接收者 openid 列表
     * @param templateId 模板 ID
     * @param url 点击消息跳转的 URL（可为空）
     * @param data 模板数据
     * @return 成功发送数量
     */
    @Override
    public int batchSendTemplateMessage(List<String> openIds, String templateId, String url, 
                                        Map<String, TemplateDataItem> data) {
        if (openIds == null || openIds.isEmpty()) {
            log.warn("批量发送模板消息：openid 列表为空");
            return 0;
        }
        
        int successCount = 0;
        int failCount = 0;
        
        for (String openId : openIds) {
            try {
                sendTemplateMessage(openId, templateId, url, data);
                successCount++;
            } catch (Exception e) {
                failCount++;
                log.error("批量发送模板消息失败，openid={}", openId, e);
                // 继续发送下一个，不中断整个批量流程
            }
        }
        
        log.info("批量发送模板消息完成，总数={}, 成功={}, 失败={}", openIds.size(), successCount, failCount);
        return successCount;
    }
}
