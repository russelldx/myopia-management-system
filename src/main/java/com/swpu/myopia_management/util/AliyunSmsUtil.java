package com.swpu.myopia_management.util;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * 阿里云短信服务工具类
 * 使用阿里云官方SDK，更加稳定可靠
 *
 */
@Slf4j
@Component
public class AliyunSmsUtil {

    /**
     * 阿里云短信服务AccessKeyId
     */
    @Value("${sms.access-key-id:}")
    private String accessKeyId;

    /**
     * 阿里云短信服务AccessKeySecret
     */
    @Value("${sms.access-key-secret:}")
    private String accessKeySecret;

    /**
     * 短信签名
     */
    @Value("${sms.sign-name:}")
    private String signName;

    /**
     * 短信模板Code
     */
    @Value("${sms.template-code:}")
    private String templateCode;

    /**
     * 地域ID
     */
    @Value("${sms.region-id:cn-hangzhou}")
    private String regionId;

    /**
     * 阿里云短信客户端
     */
    private Client client;

    /**
     * 初始化阿里云短信客户端
     */
    @PostConstruct
    public void init() {
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret)
                    .setEndpoint("dysmsapi.aliyuncs.com");

            client = new Client(config);
            log.info("accessKeyId: {}", accessKeyId);
            log.info("accessKeySecret: {}", accessKeySecret);
            log.info("signName: {}", signName);
            log.info("templateCode: {}", templateCode);
            log.info("阿里云短信客户端初始化成功");
        } catch (Exception e) {
            log.error("阿里云短信客户端初始化失败", e);
        }
    }

    /**
     * 生成6位随机数字验证码
     *
     * @return 6位数字验证码
     */
    public String generateVerificationCode() {
        return RandomUtil.randomNumbers(6);
    }

    /**
     * 发送短信验证码
     *
     * @param phoneNumber 手机号码
     * @param code        验证码
     * @return 发送结果 true-成功 false-失败
     */
    public  boolean sendVerificationCode(String phoneNumber, String code) {
        if (client == null) {
            log.error("阿里云短信客户端未初始化");
            return false;
        }

        try {
            // 构建模板参数
            Map<String, String> templateParam = new HashMap<>();
            templateParam.put("code", code);
            
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(phoneNumber)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam(JSONUtil.toJsonStr(templateParam));

            SendSmsResponse response = client.sendSms(sendSmsRequest);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("短信发送成功，手机号: {}, 请求ID: {}", phoneNumber, response.getBody().getRequestId());
                return true;
            } else {
                log.error("短信发送失败，手机号: {}, 错误码: {}, 错误信息: {}", 
                         phoneNumber, 
                         response.getBody().getCode(), 
                         response.getBody().getMessage());
                return false;
            }
        } catch (Exception e) {
            log.error("发送短信验证码异常，手机号: {}", phoneNumber, e);
            return false;
        }
    }

    /**
     * 验证手机号格式
     *
     * @param phoneNumber 手机号
     * @return true-格式正确 false-格式错误
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }
        return phoneNumber.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 发送验证码的便捷方法（自动生成验证码并发送）
     *
     * @param phoneNumber 手机号码
     * @return 验证码字符串，发送失败返回null
     */
    public String sendCode(String phoneNumber) {
        // 验证手机号格式
        if (!isValidPhoneNumber(phoneNumber)) {
            log.warn("手机号格式不正确: {}", phoneNumber);
            return null;
        }

        // 生成验证码
        String code = generateVerificationCode();
        
        // 发送短信
        boolean success = sendVerificationCode(phoneNumber, code);
        
        if (success) {
            log.info("验证码已发送至手机号: {}", phoneNumber);
            return code;
        } else {
            log.error("验证码发送失败，手机号: {}", phoneNumber);
            return null;
        }
    }

    /**
     * 批量发送短信（多个手机号相同内容）
     *
     * @param phoneNumbers 手机号列表，用逗号分隔
     * @param code         验证码
     * @return 发送结果 true-成功 false-失败
     */
    public boolean sendBatchSms(String phoneNumbers, String code) {
        if (client == null) {
            log.error("阿里云短信客户端未初始化");
            return false;
        }

        try {
            Map<String, String> templateParam = new HashMap<>();
            templateParam.put("code", code);
            
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(phoneNumbers)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam(JSONUtil.toJsonStr(templateParam));

            SendSmsResponse response = client.sendSms(sendSmsRequest);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("批量短信发送成功，手机号: {}, 请求ID: {}", phoneNumbers, response.getBody().getRequestId());
                return true;
            } else {
                log.error("批量短信发送失败，手机号: {}, 错误码: {}, 错误信息: {}", 
                         phoneNumbers, 
                         response.getBody().getCode(), 
                         response.getBody().getMessage());
                return false;
            }
        } catch (Exception e) {
            log.error("批量发送短信验证码异常，手机号: {}", phoneNumbers, e);
            return false;
        }
    }
}