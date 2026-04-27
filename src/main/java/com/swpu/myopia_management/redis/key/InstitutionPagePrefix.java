package com.swpu.myopia_management.redis.key;

/**
 * 机构分页查询缓存前缀
 * @date 2026/3/18
 */
public class InstitutionPagePrefix extends BasePrefix {
    
    public InstitutionPagePrefix(String prefix) {
        super(prefix);
    }
    
    public InstitutionPagePrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 机构分页查询缓存
     */
    public static InstitutionPagePrefix INSTITUTION_PAGE = new InstitutionPagePrefix("institution:page:", TTL_5_MINUTES);
}
