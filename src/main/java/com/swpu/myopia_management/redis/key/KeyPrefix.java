package com.swpu.myopia_management.redis.key;

/**
 * KeyPrefix
 * Redis key前缀接口
 * @author russell
 * @date 2026/1/29
 */
public interface KeyPrefix {
    /**
     * 获取过期时间
     * @return 过期时间（秒）
     */
    int getExpireSeconds();

    /**
     * 获取key前缀
     * @return key前缀
     */
    String getPrefix();

}
