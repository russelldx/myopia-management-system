package com.swpu.myopia_management.redis.key;

/**
 * 机构缓存前缀
 * @date 2026/4/7
 */
public class InstitutionPrefix extends BasePrefix {
    
    public InstitutionPrefix(String prefix) {
        super(prefix);
    }
    
    public InstitutionPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 机构分页查询缓存
     */
    public static InstitutionPrefix INSTITUTION_PAGE = new InstitutionPrefix("institution:page:", TTL_5_MINUTES);
    
    /**
     * 机构详情缓存
     */
    public static InstitutionPrefix INSTITUTION_DETAIL = new InstitutionPrefix("institution:detail:", TTL_5_MINUTES);
    
    /**
     * 所有机构列表缓存（下拉选择用）
     */
    public static InstitutionPrefix INSTITUTION_ALL = new InstitutionPrefix("institution:all:", TTL_5_MINUTES);
}
