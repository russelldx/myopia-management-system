package com.swpu.myopia_management.redis.key;

/**
 * VerificationCodeKey
 * 验证码相关Redis键前缀
 *
 */
public class VerificationCodeKey extends BasePrefix {
    
    // 登录验证码前缀，5分钟过期
    public static VerificationCodeKey LOGIN_CODE = new VerificationCodeKey("login:code:", 300);
    
    // 忘记密码验证码前缀，5分钟过期
    public static VerificationCodeKey FORGOT_PASSWORD_CODE = new VerificationCodeKey("forgot:password:code:", 300);
    
    // 绑定学生账号验证码前缀，5分钟过期
    public static VerificationCodeKey BIND_STUDENT_CODE = new VerificationCodeKey("bind:student:code:", 300);
    
    public VerificationCodeKey(String prefix) {
        super(prefix);
    }
    
    public VerificationCodeKey(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
}