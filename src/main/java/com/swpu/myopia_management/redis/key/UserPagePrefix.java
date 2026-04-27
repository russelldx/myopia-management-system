package com.swpu.myopia_management.redis.key;

/**
 * 用户分页查询缓存前缀
 * @date 2026/3/18
 */
public class UserPagePrefix extends BasePrefix {
    
    public UserPagePrefix(String prefix) {
        super(prefix);
    }
    
    public UserPagePrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 用户分页查询缓存
     */
    public static UserPagePrefix USER_PAGE = new UserPagePrefix("user:page:", TTL_5_MINUTES);
}
