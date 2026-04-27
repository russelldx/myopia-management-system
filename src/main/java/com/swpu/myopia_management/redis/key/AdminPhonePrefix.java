package com.swpu.myopia_management.redis.key;

/**
 * AdminPhonePrefix
 * 管理员手机号缓存键
 * @author russell
 * @date 2026/3/26
 */
public class AdminPhonePrefix extends BasePrefix{
    public AdminPhonePrefix(String prefix) {
        super(prefix);
    }

    public AdminPhonePrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private static final int TTL_24_HOURS = 24 * 60 * 60;

    public static AdminPhonePrefix adminPhones = new AdminPhonePrefix("adminPhone", TTL_24_HOURS);
}
