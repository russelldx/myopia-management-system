package com.swpu.myopia_management.redis.key;

import lombok.AllArgsConstructor;
import lombok.Setter;

/**
 * BasePrefix
 * 基础缓存键前缀类
 * @author russell
 * @date 2026/1/29
 */
@AllArgsConstructor
@Setter
public abstract class BasePrefix implements KeyPrefix {
    /**
     * 过期时间（秒）
     */
    private int expireSeconds;

    /**
     * 缓存键前缀
     */
    private String prefix;
    public BasePrefix(String prefix) {
        this(0,prefix);
    }

    @Override
    public String getPrefix() {
        return prefix;
    }

    @Override
    public int getExpireSeconds() {
        return expireSeconds;
    }
}
